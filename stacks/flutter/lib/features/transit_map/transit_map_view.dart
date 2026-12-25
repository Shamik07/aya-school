import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';
import 'package:stacked/stacked.dart';

import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/dms/mock_dms_api.dart';
import '../../core/microsite_transit/microsite_transit_api.dart';
import '../../core/microsite_transit/microsite_transit_models.dart';
import '../../core/microsite_transit/mock_microsite_transit_api.dart';
import '../../core/ops/ops_api.dart';
import '../dms/entity_document_vault.dart';
import 'transit_map_view_model.dart';

/// Stage 4 (`S4.5`) $0 `flutter_map` Geospatial Discovery, School Bus Fleet &
/// Route Stops CRUD, and Guardian-Opt-In `Locate My Child` (24-Hour Retention).
class TransitMapView extends StatefulWidget {
  const TransitMapView({
    required this.authApi,
    this.opsApi,
    this.micrositeTransitApi,
    this.dmsApi,
    this.filePicker,
    this.fileDownloader,
    this.initialTab = TransitHubTab.publicSchoolsMap,
    this.enableNetworkMapTiles,
    this.diagnostics = const NoopDiagnostics(),
    this.embedded = false,
    super.key,
  });

  final AuthApi authApi;
  final OpsApi? opsApi;
  final MicrositeTransitApi? micrositeTransitApi;
  final DmsApi? dmsApi;
  final FilePickerAdapter? filePicker;
  final FileDownloadAdapter? fileDownloader;
  final TransitHubTab initialTab;
  final bool? enableNetworkMapTiles;
  final Diagnostics diagnostics;
  final bool embedded;

  @override
  State<TransitMapView> createState() => _TransitMapViewState();
}

class _TransitMapViewState extends State<TransitMapView> {
  late final MicrositeTransitApi _transitApi =
      widget.micrositeTransitApi ??
      MockMicrositeTransitApi(authApi: widget.authApi);
  late final DmsApi _dmsApi =
      widget.dmsApi ?? MockDmsApi(authApi: widget.authApi);
  late final FilePickerAdapter _filePicker =
      widget.filePicker ?? MemoryFilePickerAdapter();
  late final FileDownloadAdapter _fileDownloader =
      widget.fileDownloader ?? MemoryFileDownloadAdapter();

  final TextEditingController _mapSearchCtrl = TextEditingController();

  @override
  void dispose() {
    _mapSearchCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<TransitMapViewModel>.reactive(
      viewModelBuilder:
          () => TransitMapViewModel(
            authApi: widget.authApi,
            micrositeTransitApi: _transitApi,
            diagnostics: widget.diagnostics,
            initialTab: widget.initialTab,
          ),
      onViewModelReady: (model) {
        final width =
            WidgetsBinding
                .instance
                .platformDispatcher
                .views
                .firstOrNull
                ?.physicalSize
                .width ??
            1280;
        final dpr =
            WidgetsBinding
                .instance
                .platformDispatcher
                .views
                .firstOrNull
                ?.devicePixelRatio ??
            1.0;
        final logicalWidth = width / (dpr <= 0 ? 1.0 : dpr);
        unawaited(
          model.load(
            autoSelectOnWide:
                logicalWidth >= AppMasterDetailScaffold.splitBreakpoint,
          ),
        );
      },
      builder: (context, model, _) {
        final tabs = <TransitHubTab>[
          TransitHubTab.publicSchoolsMap,
          if (model.isSignedIn) TransitHubTab.busFleetCrud,
          if (model.canAccessLocateTab) TransitHubTab.locateMyChild,
        ];

        return AppPageScaffold(
          appBar:
              widget.embedded
                  ? null
                  : AppBar(title: const Text('Maps & School Transit')),
          title: widget.embedded ? 'Maps & School Transit' : null,
          subtitle:
              'School map directory, bus routes, and parent-controlled child location safety',
          onRefresh: () => model.load(),
          actions: [
            if (model.activeTab == TransitHubTab.busFleetCrud &&
                model.canManageFleet)
              AppButton(
                label: 'Add School Bus',
                icon: Icons.directions_bus_outlined,
                onPressed: () => unawaited(_openCreateOrEditBusSheet(model)),
              ),
          ],
          body: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              SingleChildScrollView(
                scrollDirection: Axis.horizontal,
                child: Row(
                  children: [
                    for (var i = 0; i < tabs.length; i++) ...[
                      if (i > 0) const SizedBox(width: 8),
                      ChoiceChip(
                        key: ValueKey<String>('transit_tab_${tabs[i].name}'),
                        label: Text(tabs[i].label),
                        selected: model.activeTab == tabs[i],
                        onSelected: (_) => unawaited(model.setTab(tabs[i])),
                      ),
                    ],
                  ],
                ),
              ),
              const SizedBox(height: 16),
              if (model.errorMessage != null)
                AppErrorState(
                  title: 'Transit hub unavailable',
                  message: model.errorMessage!,
                  onRetry: () => model.load(),
                )
              else if (model.isBusy && !model.hasLoaded)
                const AppSkeletonList(label: 'Loading maps and fleet routes')
              else
                switch (model.activeTab) {
                  TransitHubTab.publicSchoolsMap => _buildPublicSchoolsMapTab(
                    context,
                    model,
                  ),
                  TransitHubTab.busFleetCrud => _buildBusFleetCrudTab(
                    context,
                    model,
                  ),
                  TransitHubTab.locateMyChild => _buildLocateMyChildTab(
                    context,
                    model,
                  ),
                },
            ],
          ),
        );
      },
    );
  }

  // ---------------------------------------------------------------------------
  // Tab 1: Public Map of Schools
  // ---------------------------------------------------------------------------

  Widget _buildPublicSchoolsMapTab(
    BuildContext context,
    TransitMapViewModel model,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final bundle = model.publicMap;
    final pins = bundle?.pins ?? const <PublicSchoolMapPin>[];
    final selected = model.selectedSchoolPin;
    final center =
        selected != null
            ? LatLng(selected.lat, selected.lng)
            : const LatLng(18.5204, 73.8567);

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Card(
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Row(
                  children: [
                    Expanded(
                      child: AppTextField(
                        label: 'Search schools, city, or board',
                        controller: _mapSearchCtrl,
                      ),
                    ),
                    const SizedBox(width: 8),
                    AppButton(
                      label: 'Search',
                      icon: Icons.search,
                      onPressed:
                          () => unawaited(
                            model.filterPublicMap(query: _mapSearchCtrl.text),
                          ),
                    ),
                  ],
                ),
                if (model.knownCities.isNotEmpty) ...[
                  const SizedBox(height: 12),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      ChoiceChip(
                        label: const Text('All Cities'),
                        selected: model.selectedCityFilter == null,
                        onSelected:
                            (_) => unawaited(
                              model.filterPublicMap(clearCity: true),
                            ),
                      ),
                      for (final city in model.knownCities)
                        ChoiceChip(
                          label: Text(city),
                          selected: model.selectedCityFilter == city,
                          onSelected:
                              (_) =>
                                  unawaited(model.filterPublicMap(city: city)),
                        ),
                    ],
                  ),
                ],
              ],
            ),
          ),
        ),
        const SizedBox(height: 12),
        Card(
          clipBehavior: Clip.antiAlias,
          child: SizedBox(
            height: 340,
            child: Semantics(
              label:
                  'Map of ${pins.length} public schools${selected != null ? ', currently selected ${selected.title}' : ''}',
              child: FlutterMap(
                key: ValueKey<String>(
                  'public_schools_flutter_map_${selected?.guestSchoolId ?? 0}',
                ),
                options: MapOptions(
                  initialCenter: center,
                  initialZoom: 11.5,
                  backgroundColor: scheme.surfaceContainerLowest,
                ),
                children: [
                  TileLayer(
                    urlTemplate: MapTileConfig.effectiveTileLayerUrl(
                      apiProvidedTemplate: bundle?.tileUrlTemplate,
                      enableNetworkMapTiles: widget.enableNetworkMapTiles,
                    ),
                    userAgentPackageName: MapTileConfig.userAgentPackageName,
                    tileProvider: MapTileConfig.createTileProvider(
                      enableNetworkMapTiles: widget.enableNetworkMapTiles,
                    ),
                  ),
                  MarkerLayer(
                    markers: [
                      for (final pin in pins)
                        Marker(
                          key: ValueKey<String>(
                            'school_map_pin_${pin.guestSchoolId}',
                          ),
                          point: LatLng(pin.lat, pin.lng),
                          width: 56,
                          height: 56,
                          child: Semantics(
                            button: true,
                            selected:
                                pin.guestSchoolId == selected?.guestSchoolId,
                            label: pin.title,
                            child: Material(
                              color:
                                  pin.guestSchoolId == selected?.guestSchoolId
                                      ? scheme.primary
                                      : scheme.secondaryContainer,
                              shape: CircleBorder(
                                side: BorderSide(
                                  color: scheme.surface,
                                  width: 2,
                                ),
                              ),
                              child: InkWell(
                                customBorder: const CircleBorder(),
                                onTap:
                                    () => model.selectSchoolPin(
                                      pin.guestSchoolId,
                                    ),
                                child: Center(
                                  child: Icon(
                                    Icons.school_rounded,
                                    color:
                                        pin.guestSchoolId ==
                                                selected?.guestSchoolId
                                            ? scheme.onPrimary
                                            : scheme.onSecondaryContainer,
                                    size: 24,
                                  ),
                                ),
                              ),
                            ),
                          ),
                        ),
                    ],
                  ),
                ],
              ),
            ),
          ),
        ),
        const SizedBox(height: 12),
        if (selected == null)
          const AppEmptyState(
            title: 'No matching schools on map',
            message: 'Clear city or search filters to view geocoded campuses.',
            icon: Icons.map_outlined,
          )
        else
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      if (selected.isPrime)
                        const AppStatusBadge(
                          label: 'Aya Prime Campus',
                          tone: AppStatusTone.primary,
                          icon: Icons.verified_outlined,
                        ),
                      if (selected.board != null)
                        AppStatusBadge(
                          label: selected.board!,
                          tone: AppStatusTone.neutral,
                        ),
                      if (selected.ratingAvg != null)
                        AppStatusBadge(
                          label:
                              '${selected.ratingAvg!.toStringAsFixed(1)} (${selected.reviewCount})',
                          tone: AppStatusTone.primary,
                          icon: Icons.star_rounded,
                        ),
                    ],
                  ),
                  const SizedBox(height: 8),
                  Text(
                    '${selected.title} (${selected.abb})',
                    style: theme.textTheme.titleLarge?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    [
                      if (selected.address != null) selected.address!,
                      if (selected.city != null) selected.city!,
                      if (selected.feeBand != null) selected.feeBand!,
                    ].join(' • '),
                    style: theme.textTheme.bodyMedium?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                  const SizedBox(height: 16),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      AppButton(
                        label: 'Open School Page',
                        icon: Icons.open_in_new_rounded,
                        onPressed:
                            () => unawaited(
                              Navigator.of(context).pushNamed(
                                AppRoutes.guestMicrosite,
                                arguments: selected.guestSchoolId,
                              ),
                            ),
                      ),
                      for (final other in pins)
                        if (other.guestSchoolId != selected.guestSchoolId)
                          ActionChip(
                            label: Text('Select ${other.title}'),
                            onPressed:
                                () =>
                                    model.selectSchoolPin(other.guestSchoolId),
                          ),
                    ],
                  ),
                ],
              ),
            ),
          ),
      ],
    );
  }

  // ---------------------------------------------------------------------------
  // Tab 2: School Bus Fleet & Route CRUD
  // ---------------------------------------------------------------------------

  Widget _buildBusFleetCrudTab(
    BuildContext context,
    TransitMapViewModel model,
  ) {
    final selectedBus = model.selectedBus;
    final boundedHeight = (MediaQuery.sizeOf(context).height - 88).clamp(
      480.0,
      960.0,
    );
    return SizedBox(
      height: boundedHeight,
      child: AppMasterDetailScaffold(
        hasSelection: selectedBus != null,
        onClearSelection: () => model.selectBus(null),
        detailTitle:
            selectedBus == null
                ? null
                : '${selectedBus.busName} (${selectedBus.registrationNumber ?? selectedBus.busAbb})',
        emptyDetailTitle: 'Select a school bus',
        emptyDetailMessage:
            'Inspect route stops on the map, driver licenses, and assigned students.',
        emptyDetailIcon: Icons.directions_bus_outlined,
        master: SingleChildScrollView(
          padding: const EdgeInsets.all(8),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              if (model.buses.isEmpty)
                const AppEmptyState(
                  title: 'No school buses registered',
                  message: 'Add a school bus to manage routes and compliance.',
                  icon: Icons.directions_bus_outlined,
                )
              else
                for (final bus in model.buses) ...[
                  Card(
                    color:
                        bus.busId == selectedBus?.busId
                            ? Theme.of(context).colorScheme.secondaryContainer
                            : null,
                    child: ListTile(
                      key: ValueKey<String>('fleet_bus_tile_${bus.busId}'),
                      leading: const Icon(Icons.directions_bus_outlined),
                      title: Text(
                        '${bus.busName} • ${bus.registrationNumber ?? bus.busAbb}',
                      ),
                      subtitle: Text(
                        '${bus.routeTitle ?? 'Unassigned Route'} • ${bus.stops.length} stops • ${bus.assignedStudentCount}/${bus.capacity} riders',
                      ),
                      trailing: AppStatusBadge(
                        label: _humanizeRouteStatus(
                          bus.isOperational ? bus.routeStatus : 'offline',
                        ),
                        tone:
                            bus.isOperational
                                ? AppStatusTone.primary
                                : AppStatusTone.warning,
                      ),
                      onTap: () => model.selectBus(bus.busId),
                    ),
                  ),
                  const SizedBox(height: 8),
                ],
            ],
          ),
        ),
        detail:
            selectedBus == null
                ? null
                : SingleChildScrollView(
                  padding: const EdgeInsets.all(12),
                  child: _buildBusDetailPane(context, model, selectedBus),
                ),
      ),
    );
  }

  Widget _buildBusDetailPane(
    BuildContext context,
    TransitMapViewModel model,
    SchoolBusDetail bus,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    final stopPoints = <LatLng>[
      for (final s in bus.stops) LatLng(s.lat, s.lng),
    ];
    final mapCenter =
        bus.lat != null && bus.lng != null
            ? LatLng(bus.lat!, bus.lng!)
            : (stopPoints.isNotEmpty
                ? stopPoints.first
                : const LatLng(18.5204, 73.8567));

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Card(
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Wrap(
                  alignment: WrapAlignment.spaceBetween,
                  crossAxisAlignment: WrapCrossAlignment.center,
                  spacing: 12,
                  runSpacing: 8,
                  children: [
                    Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          '${bus.busName} (${bus.registrationNumber ?? bus.busAbb})',
                          style: theme.textTheme.titleLarge?.copyWith(
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                        Text(
                          '${bus.routeTitle ?? 'Campus Transit Route'} • Capacity ${bus.capacity} seats',
                          style: theme.textTheme.bodyMedium?.copyWith(
                            color: scheme.onSurfaceVariant,
                          ),
                        ),
                      ],
                    ),
                    if (model.canManageFleet)
                      Wrap(
                        spacing: 8,
                        children: [
                          OutlinedButton.icon(
                            onPressed:
                                () => unawaited(
                                  _openCreateOrEditBusSheet(
                                    model,
                                    existing: bus,
                                  ),
                                ),
                            icon: const Icon(Icons.edit_outlined, size: 16),
                            label: const Text('Edit Bus'),
                          ),
                          OutlinedButton.icon(
                            onPressed:
                                model.isSaving
                                    ? null
                                    : () async {
                                      final confirmed = await showDialog<bool>(
                                        context: context,
                                        builder:
                                            (dlgCtx) => AppConfirmationDialog(
                                              title: 'Delete ${bus.busName}?',
                                              message:
                                                  'Remove this bus and its route assignments?',
                                              confirmLabel: 'Delete',
                                              cancelLabel: 'Cancel',
                                              isDestructive: true,
                                              onCancel:
                                                  () => Navigator.of(
                                                    dlgCtx,
                                                  ).pop(false),
                                              onConfirm:
                                                  () => Navigator.of(
                                                    dlgCtx,
                                                  ).pop(true),
                                            ),
                                      );
                                      if (confirmed == true) {
                                        await model.deleteBus(bus.busId);
                                      }
                                    },
                            icon: const Icon(Icons.delete_outline, size: 16),
                            label: const Text('Delete'),
                          ),
                        ],
                      ),
                  ],
                ),
                const SizedBox(height: 12),
                SizedBox(
                  height: 240,
                  child: ClipRRect(
                    borderRadius: BorderRadius.circular(12),
                    child: Semantics(
                      label:
                          'Route map for ${bus.busName} with ${bus.stops.length} stops',
                      child: FlutterMap(
                        key: ValueKey<String>(
                          'bus_route_map_${bus.busId}_${bus.stops.length}',
                        ),
                        options: MapOptions(
                          initialCenter: mapCenter,
                          initialZoom: 13.0,
                          backgroundColor: scheme.surfaceContainerLowest,
                        ),
                        children: [
                          TileLayer(
                            urlTemplate: MapTileConfig.effectiveTileLayerUrl(
                              enableNetworkMapTiles:
                                  widget.enableNetworkMapTiles,
                            ),
                            userAgentPackageName:
                                MapTileConfig.userAgentPackageName,
                            tileProvider: MapTileConfig.createTileProvider(
                              enableNetworkMapTiles:
                                  widget.enableNetworkMapTiles,
                            ),
                          ),
                          if (stopPoints.length >= 2)
                            PolylineLayer(
                              polylines: [
                                Polyline(
                                  points: stopPoints,
                                  strokeWidth: 4,
                                  color: scheme.primary,
                                ),
                              ],
                            ),
                          MarkerLayer(
                            markers: [
                              for (final s in bus.stops)
                                Marker(
                                  point: LatLng(s.lat, s.lng),
                                  width: 36,
                                  height: 36,
                                  child: DecoratedBox(
                                    decoration: BoxDecoration(
                                      color: scheme.secondaryContainer,
                                      shape: BoxShape.circle,
                                      border: Border.all(color: scheme.primary),
                                    ),
                                    child: Center(
                                      child: Text(
                                        '${s.stopOrder}',
                                        style: theme.textTheme.labelSmall
                                            ?.copyWith(
                                              color:
                                                  scheme.onSecondaryContainer,
                                              fontWeight: FontWeight.w700,
                                            ),
                                      ),
                                    ),
                                  ),
                                ),
                              if (bus.lat != null && bus.lng != null)
                                Marker(
                                  point: LatLng(bus.lat!, bus.lng!),
                                  width: 44,
                                  height: 44,
                                  child: Transform.translate(
                                    offset:
                                        bus.stops.any(
                                              (s) =>
                                                  (s.lat - bus.lat!).abs() <
                                                      0.0005 &&
                                                  (s.lng - bus.lng!).abs() <
                                                      0.0005,
                                            )
                                            ? const Offset(0, -16)
                                            : Offset.zero,
                                    child: DecoratedBox(
                                      decoration: BoxDecoration(
                                        color: scheme.primary,
                                        shape: BoxShape.circle,
                                        border: Border.all(
                                          color: scheme.surface,
                                          width: 2,
                                        ),
                                      ),
                                      child: Icon(
                                        Icons.directions_bus_rounded,
                                        color: scheme.onPrimary,
                                        size: 22,
                                      ),
                                    ),
                                  ),
                                ),
                            ],
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 12),

        // Drivers
        Card(
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      'Drivers (${bus.drivers.length})',
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    if (model.canManageFleet)
                      OutlinedButton.icon(
                        onPressed:
                            () => unawaited(
                              _openAddDriverSheet(model, bus.busId),
                            ),
                        icon: const Icon(Icons.person_add_outlined, size: 16),
                        label: const Text('Add Driver'),
                      ),
                  ],
                ),
                const SizedBox(height: 8),
                if (bus.drivers.isEmpty)
                  Text(
                    'No drivers assigned yet.',
                    style: theme.textTheme.bodySmall,
                  )
                else
                  for (final d in bus.drivers)
                    ListTile(
                      contentPadding: EdgeInsets.zero,
                      leading: const Icon(Icons.badge_outlined),
                      title: Text(d.driverName),
                      subtitle: Text(
                        [
                          if (d.driverPhone != null) d.driverPhone!,
                          if (d.licenseNumber != null)
                            'Heavy License: ${d.licenseNumber!}',
                        ].join(' • '),
                      ),
                      trailing:
                          model.canManageFleet
                              ? IconButton(
                                tooltip: 'Remove driver ${d.driverName}',
                                onPressed: () async {
                                  final confirmed = await showDialog<bool>(
                                    context: context,
                                    builder:
                                        (dlgCtx) => AppConfirmationDialog(
                                          title: 'Remove Driver?',
                                          message:
                                              'Unassign ${d.driverName} from ${bus.busName}?',
                                          confirmLabel: 'Remove',
                                          cancelLabel: 'Cancel',
                                          isDestructive: true,
                                          onCancel:
                                              () => Navigator.of(
                                                dlgCtx,
                                              ).pop(false),
                                          onConfirm:
                                              () => Navigator.of(
                                                dlgCtx,
                                              ).pop(true),
                                        ),
                                  );
                                  if (confirmed == true) {
                                    await model.removeDriver(
                                      bus.busId,
                                      d.driverId,
                                    );
                                  }
                                },
                                icon: const Icon(Icons.remove_circle_outline),
                              )
                              : null,
                    ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 12),

        // Route Stops
        Card(
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      'Route Stops (${bus.stops.length})',
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    if (model.canManageFleet)
                      OutlinedButton.icon(
                        onPressed:
                            () => unawaited(
                              _openAddStopSheet(
                                model,
                                bus.busId,
                                nextOrder: bus.stops.length + 1,
                              ),
                            ),
                        icon: const Icon(
                          Icons.add_location_alt_outlined,
                          size: 16,
                        ),
                        label: const Text('Add Route Stop'),
                      ),
                  ],
                ),
                const SizedBox(height: 8),
                if (bus.stops.isEmpty)
                  Text(
                    'Add ordered GPS stops to plot the bus corridor polyline.',
                    style: theme.textTheme.bodySmall,
                  )
                else
                  for (final s in bus.stops)
                    ListTile(
                      contentPadding: EdgeInsets.zero,
                      leading: CircleAvatar(
                        radius: 14,
                        backgroundColor: scheme.primaryContainer,
                        foregroundColor: scheme.onPrimaryContainer,
                        child: Text('${s.stopOrder}'),
                      ),
                      title: Text(s.stopName),
                      subtitle: Text(
                        'Pickup: ${s.pickupTime ?? '-'} • Drop: ${s.dropTime ?? '-'} (${s.lat.toStringAsFixed(4)}, ${s.lng.toStringAsFixed(4)})',
                      ),
                      trailing:
                          model.canManageFleet
                              ? IconButton(
                                tooltip: 'Remove stop ${s.stopName}',
                                onPressed: () async {
                                  final confirmed = await showDialog<bool>(
                                    context: context,
                                    builder:
                                        (dlgCtx) => AppConfirmationDialog(
                                          title: 'Remove Stop?',
                                          message:
                                              'Remove "${s.stopName}" from ${bus.busName}?',
                                          confirmLabel: 'Remove',
                                          cancelLabel: 'Cancel',
                                          isDestructive: true,
                                          onCancel:
                                              () => Navigator.of(
                                                dlgCtx,
                                              ).pop(false),
                                          onConfirm:
                                              () => Navigator.of(
                                                dlgCtx,
                                              ).pop(true),
                                        ),
                                  );
                                  if (confirmed == true) {
                                    await model.removeStop(bus.busId, s.stopId);
                                  }
                                },
                                icon: const Icon(Icons.remove_circle_outline),
                              )
                              : null,
                    ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 12),

        // Bus Students
        Card(
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      'Bus Students (${bus.students.length})',
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    if (model.canManageFleet)
                      OutlinedButton.icon(
                        onPressed:
                            () =>
                                unawaited(_openAssignStudentSheet(model, bus)),
                        icon: const Icon(Icons.group_add_outlined, size: 16),
                        label: const Text('Assign Student'),
                      ),
                  ],
                ),
                const SizedBox(height: 8),
                if (bus.students.isEmpty)
                  Text(
                    'No student riders assigned to this bus yet.',
                    style: theme.textTheme.bodySmall,
                  )
                else
                  for (final st in bus.students)
                    ListTile(
                      contentPadding: EdgeInsets.zero,
                      leading: const Icon(Icons.person_pin_circle_outlined),
                      title: Text(st.studentName),
                      subtitle: Text(
                        'Student #${st.studentId}${st.stopId != null ? ' • Stop #${st.stopId}' : ''}',
                      ),
                      trailing: Wrap(
                        spacing: 4,
                        crossAxisAlignment: WrapCrossAlignment.center,
                        children: [
                          AppStatusBadge(
                            label:
                                st.locationTrackingOptIn
                                    ? 'Location sharing on'
                                    : 'Location sharing off',
                            tone:
                                st.locationTrackingOptIn
                                    ? AppStatusTone.primary
                                    : AppStatusTone.neutral,
                          ),
                          if (model.canManageFleet)
                            IconButton(
                              tooltip: 'Remove student ${st.studentName}',
                              onPressed: () async {
                                final confirmed = await showDialog<bool>(
                                  context: context,
                                  builder:
                                      (dlgCtx) => AppConfirmationDialog(
                                        title: 'Remove Student Rider?',
                                        message:
                                            'Remove ${st.studentName} from ${bus.busName}?',
                                        confirmLabel: 'Remove',
                                        cancelLabel: 'Cancel',
                                        isDestructive: true,
                                        onCancel:
                                            () =>
                                                Navigator.of(dlgCtx).pop(false),
                                        onConfirm:
                                            () =>
                                                Navigator.of(dlgCtx).pop(true),
                                      ),
                                );
                                if (confirmed == true) {
                                  await model.removeStudent(
                                    bus.busId,
                                    st.studentId,
                                  );
                                }
                              },
                              icon: const Icon(Icons.remove_circle_outline),
                            ),
                        ],
                      ),
                    ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 12),

        // Heavy Driver License & Bus Compliance DMS Vault
        EntityDocumentVault(
          authApi: widget.authApi,
          dmsApi: _dmsApi,
          filePicker: _filePicker,
          fileDownloader: _fileDownloader,
          entityType: 'school_bus',
          entityId: bus.busId,
          entityLabel:
              'Heavy Driver License & RTO Compliance • Bus ${bus.registrationNumber ?? bus.busName}',
          defaultScope: DmsVisibilityScope.operationsCompliance,
          diagnostics: widget.diagnostics,
        ),
      ],
    );
  }

  // ---------------------------------------------------------------------------
  // Tab 3: Locate My Child (Strict Guardian-Opt-In & 24h Rolling Retention)
  // ---------------------------------------------------------------------------

  Widget _buildLocateMyChildTab(
    BuildContext context,
    TransitMapViewModel model,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final candidates = model.availableStudents;
    final optedIn = model.activeConsent?.optIn == true;
    final located = model.locateBundle;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        // Prominent Privacy & 24-Hour Retention Shield Card
        Card(
          color: scheme.secondaryContainer,
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Icon(
                  Icons.privacy_tip_outlined,
                  color: scheme.onSecondaryContainer,
                  size: 28,
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Wrap(
                        spacing: 8,
                        runSpacing: 6,
                        crossAxisAlignment: WrapCrossAlignment.center,
                        children: [
                          Text(
                            'Guardian-Controlled Privacy & 24-Hour Rolling Retention',
                            style: theme.textTheme.titleMedium?.copyWith(
                              color: scheme.onSecondaryContainer,
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                          const AppStatusBadge(
                            label: '24h Auto-Purge',
                            tone: AppStatusTone.primary,
                            icon: Icons.auto_delete_outlined,
                          ),
                        ],
                      ),
                      const SizedBox(height: 6),
                      Text(
                        'Location tracking is OFF by default for every child. Only a verified linked Guardian can enable tracking, and all GPS coordinates older than 24 hours are purged automatically.',
                        style: theme.textTheme.bodyMedium?.copyWith(
                          color: scheme.onSecondaryContainer,
                        ),
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 12),

        // Child / Student Selector
        if (candidates.isNotEmpty)
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              for (final st in candidates)
                ChoiceChip(
                  key: ValueKey<String>('locate_student_chip_${st.studentId}'),
                  label: Text(
                    st.subtitle.isNotEmpty
                        ? '${st.fullName} (${st.subtitle})'
                        : st.fullName,
                  ),
                  selected: model.selectedStudentId == st.studentId,
                  onSelected:
                      (_) => unawaited(model.selectLocateStudent(st.studentId)),
                ),
            ],
          ),
        const SizedBox(height: 12),

        // Guardian Opt-In Consent Toggle
        Card(
          child: SwitchListTile(
            key: const ValueKey<String>('guardian_location_opt_in_switch'),
            secondary: Icon(
              optedIn ? Icons.gps_fixed_rounded : Icons.gps_off_rounded,
              color: optedIn ? scheme.primary : scheme.onSurfaceVariant,
            ),
            title: const Text('Guardian Transit Location Sharing Consent'),
            subtitle: Text(
              model.isGuardian
                  ? (optedIn
                      ? 'Opted-In: Live bus & transit pings active (<24h retention). Toggle off anytime to wipe stored coordinates.'
                      : 'Default OFF: Toggle on to share live school transit location for your child.')
                  : 'Read-only status: Only the child\'s verified Guardian may enable location sharing.',
            ),
            value: optedIn,
            onChanged:
                (model.isGuardian && !model.isSaving)
                    ? (value) =>
                        unawaited(model.toggleGuardianLocationConsent(value))
                    : null,
          ),
        ),
        const SizedBox(height: 16),

        // Strict Privacy Gate: NEVER render coordinates or map pins when optIn == false!
        if (!optedIn)
          Card(
            child: Padding(
              padding: const EdgeInsets.all(24),
              child: Column(
                children: [
                  Icon(
                    Icons.shield_moon_outlined,
                    size: 44,
                    color: scheme.primary,
                  ),
                  const SizedBox(height: 12),
                  Text(
                    'Location Sharing Disabled',
                    style: theme.textTheme.titleLarge?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(height: 8),
                  Text(
                    'Zero GPS coordinates are collected or displayed while Guardian opt-in is turned off.',
                    textAlign: TextAlign.center,
                    style: theme.textTheme.bodyMedium?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                ],
              ),
            ),
          )
        else
          _buildLiveLocateMapCard(context, model, located),
      ],
    );
  }

  Widget _buildLiveLocateMapCard(
    BuildContext context,
    TransitMapViewModel model,
    LocateStudentBundle? located,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final ping = located?.studentLocation;
    final bus = located?.assignedBus;
    final stopPoints = <LatLng>[
      if (bus != null)
        for (final s in bus.stops) LatLng(s.lat, s.lng),
    ];
    final activePoint =
        ping != null
            ? LatLng(ping.lat, ping.lng)
            : (bus?.lat != null && bus?.lng != null
                ? LatLng(bus!.lat!, bus.lng!)
                : (stopPoints.isNotEmpty
                    ? stopPoints.first
                    : const LatLng(18.5158, 73.8298)));

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Card(
          clipBehavior: Clip.antiAlias,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Padding(
                padding: const EdgeInsets.all(16),
                child: Wrap(
                  alignment: WrapAlignment.spaceBetween,
                  crossAxisAlignment: WrapCrossAlignment.center,
                  spacing: 12,
                  runSpacing: 8,
                  children: [
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppStatusBadge(
                          label:
                              'Status: ${_humanizeRouteStatus(ping?.routeStatus ?? bus?.routeStatus ?? 'in_transit')}',
                          tone: AppStatusTone.primary,
                          icon: Icons.directions_bus_outlined,
                        ),
                        if (ping?.speedKmh != null)
                          AppStatusBadge(
                            label: '${ping!.speedKmh!.toStringAsFixed(1)} km/h',
                            tone: AppStatusTone.neutral,
                          ),
                        AppStatusBadge(
                          label:
                              '${located?.retentionHours ?? 24}h Rolling Retention',
                          tone: AppStatusTone.primary,
                          icon: Icons.verified_user_outlined,
                        ),
                      ],
                    ),
                    if (model.canManageFleet)
                      AppButton(
                        label: 'Refresh Location',
                        icon: Icons.my_location_rounded,
                        isBusy: model.isSaving,
                        onPressed:
                            () => unawaited(model.simulateOrRefreshGpsPing()),
                      ),
                  ],
                ),
              ),
              SizedBox(
                height: 300,
                child: Semantics(
                  label:
                      'Live bus location map for ${located?.studentName ?? 'selected student'}',
                  child: FlutterMap(
                    key: const ValueKey<String>('locate_my_child_live_map'),
                    options: MapOptions(
                      initialCenter: activePoint,
                      initialZoom: 13.5,
                      backgroundColor: scheme.surfaceContainerLowest,
                    ),
                    children: [
                      TileLayer(
                        urlTemplate: MapTileConfig.effectiveTileLayerUrl(
                          enableNetworkMapTiles: widget.enableNetworkMapTiles,
                        ),
                        userAgentPackageName:
                            MapTileConfig.userAgentPackageName,
                        tileProvider: MapTileConfig.createTileProvider(
                          enableNetworkMapTiles: widget.enableNetworkMapTiles,
                        ),
                      ),
                      if (stopPoints.length >= 2)
                        PolylineLayer(
                          polylines: [
                            Polyline(
                              points: stopPoints,
                              strokeWidth: 4,
                              color: scheme.primary,
                            ),
                          ],
                        ),
                      MarkerLayer(
                        markers: [
                          if (bus != null)
                            for (final s in bus.stops)
                              Marker(
                                point: LatLng(s.lat, s.lng),
                                width: 32,
                                height: 32,
                                child: DecoratedBox(
                                  decoration: BoxDecoration(
                                    color: scheme.secondaryContainer,
                                    shape: BoxShape.circle,
                                  ),
                                  child: Center(child: Text('${s.stopOrder}')),
                                ),
                              ),
                          Marker(
                            key: const ValueKey<String>(
                              'locate_my_child_active_marker',
                            ),
                            point: activePoint,
                            width: 48,
                            height: 48,
                            child: DecoratedBox(
                              decoration: BoxDecoration(
                                color: scheme.primary,
                                shape: BoxShape.circle,
                                border: Border.all(
                                  color: scheme.onPrimary,
                                  width: 2,
                                ),
                              ),
                              child: Icon(
                                Icons.person_pin_circle_rounded,
                                color: scheme.onPrimary,
                                size: 26,
                              ),
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
              ),
              Padding(
                padding: const EdgeInsets.all(16),
                child: Text(
                  'Live Pin: ${activePoint.latitude.toStringAsFixed(4)}, ${activePoint.longitude.toStringAsFixed(4)}'
                  '${bus != null ? ' • Assigned Bus: ${bus.busName} (${bus.registrationNumber ?? bus.busAbb})' : ''}'
                  ' • Pings in <24h window: ${located?.recentPingsCount ?? model.recentPingHistory.length}',
                  style: theme.textTheme.bodyMedium,
                ),
              ),
            ],
          ),
        ),
        if (model.recentPingHistory.isNotEmpty) ...[
          const SizedBox(height: 12),
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'Recent <24h Transit Ping Log',
                    style: theme.textTheme.titleSmall?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(height: 8),
                  for (final p in model.recentPingHistory)
                    ListTile(
                      contentPadding: EdgeInsets.zero,
                      dense: true,
                      leading: const Icon(Icons.bolt_outlined),
                      title: Text(
                        '${p.lat.toStringAsFixed(4)}, ${p.lng.toStringAsFixed(4)} • ${p.routeStatus}',
                      ),
                      subtitle: Text(
                        '${p.speedKmh?.toStringAsFixed(1) ?? '0.0'} km/h • ${p.recordedAt ?? 'Just now'}',
                      ),
                    ),
                ],
              ),
            ),
          ),
        ],
      ],
    );
  }

  // ---------------------------------------------------------------------------
  // Adaptive CRUD Sheets for Bus Fleet, Drivers, Stops, and Student Riders
  // ---------------------------------------------------------------------------

  Future<void> _openCreateOrEditBusSheet(
    TransitMapViewModel model, {
    SchoolBusDetail? existing,
  }) async {
    final nameCtrl = TextEditingController(text: existing?.busName ?? '');
    final plateCtrl = TextEditingController(
      text: existing?.registrationNumber ?? '',
    );
    final routeCtrl = TextEditingController(text: existing?.routeTitle ?? '');
    final capCtrl = TextEditingController(text: '${existing?.capacity ?? 40}');
    var operational = existing?.isOperational ?? true;
    final formKey = GlobalKey<FormState>();

    final saved = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: existing == null ? 'Add School Bus' : 'Edit School Bus',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [nameCtrl, plateCtrl, routeCtrl, capCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Bus Name',
                      controller: nameCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Bus name is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Registration Plate (e.g. MH-12-CD-3090)',
                      controller: plateCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Registration plate is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(label: 'Route Title', controller: routeCtrl),
                    const SizedBox(height: 12),
                    AppTextField(label: 'Seat Capacity', controller: capCtrl),
                    if (existing != null) ...[
                      const SizedBox(height: 8),
                      SwitchListTile(
                        contentPadding: EdgeInsets.zero,
                        title: const Text('Operational'),
                        value: operational,
                        onChanged:
                            (val) => setSheetState(() => operational = val),
                      ),
                    ],
                    const SizedBox(height: 16),
                    AppButton(
                      label: existing == null ? 'Create Bus' : 'Save Bus',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final cap = int.tryParse(capCtrl.text.trim()) ?? 40;
                        final ok =
                            existing == null
                                ? await model.createBus(
                                  busName: nameCtrl.text.trim(),
                                  registrationNumber: plateCtrl.text.trim(),
                                  routeTitle: routeCtrl.text.trim(),
                                  capacity: cap,
                                )
                                : await model.updateBus(
                                  existing.busId,
                                  busName: nameCtrl.text.trim(),
                                  registrationNumber: plateCtrl.text.trim(),
                                  routeTitle: routeCtrl.text.trim(),
                                  capacity: cap,
                                  isOperational: operational,
                                );
                        if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(ok);
                      },
                    ),
                  ],
                ),
              );
            },
          ),
        );
      },
    );

    if (saved == true && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            existing == null ? 'School bus added.' : 'School bus updated.',
          ),
        ),
      );
    }
  }

  Future<void> _openAddDriverSheet(TransitMapViewModel model, int busId) async {
    final nameCtrl = TextEditingController();
    final phoneCtrl = TextEditingController();
    final licenseCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();

    final saved = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Assign Bus Driver',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [nameCtrl, phoneCtrl, licenseCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(
                  label: 'Driver Full Name',
                  controller: nameCtrl,
                  validator:
                      (v) =>
                          v == null || v.trim().isEmpty
                              ? 'Driver name is required'
                              : null,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Driver Mobile Phone',
                  controller: phoneCtrl,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Heavy Motor Driving License #',
                  controller: licenseCtrl,
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Save Driver',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final ok = await model.addDriver(
                      busId,
                      driverName: nameCtrl.text.trim(),
                      driverPhone: phoneCtrl.text.trim(),
                      licenseNumber: licenseCtrl.text.trim(),
                    );
                    if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(ok);
                  },
                ),
              ],
            ),
          ),
        );
      },
    );

    if (saved == true && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Driver added to bus roster.')),
      );
    }
  }

  Future<void> _openAddStopSheet(
    TransitMapViewModel model,
    int busId, {
    required int nextOrder,
  }) async {
    final nameCtrl = TextEditingController();
    final orderCtrl = TextEditingController(text: '$nextOrder');
    final latCtrl = TextEditingController(text: '18.5180');
    final lngCtrl = TextEditingController(text: '73.8410');
    final pickupCtrl = TextEditingController(text: '07:30 AM');
    final dropCtrl = TextEditingController(text: '03:30 PM');
    final formKey = GlobalKey<FormState>();

    final saved = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Add Ordered Route Stop',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [
            nameCtrl,
            orderCtrl,
            latCtrl,
            lngCtrl,
            pickupCtrl,
            dropCtrl,
          ],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(
                  label: 'Stop Name',
                  controller: nameCtrl,
                  validator:
                      (v) =>
                          v == null || v.trim().isEmpty
                              ? 'Stop name is required'
                              : null,
                ),
                const SizedBox(height: 12),
                AppTextField(label: 'Stop Order', controller: orderCtrl),
                const SizedBox(height: 12),
                Row(
                  children: [
                    Expanded(
                      child: AppTextField(
                        label: 'Latitude',
                        controller: latCtrl,
                      ),
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: AppTextField(
                        label: 'Longitude',
                        controller: lngCtrl,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                Row(
                  children: [
                    Expanded(
                      child: AppTextField(
                        label: 'Pickup Time',
                        controller: pickupCtrl,
                      ),
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: AppTextField(
                        label: 'Drop Time',
                        controller: dropCtrl,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Save Route Stop',
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final ok = await model.addStop(
                      busId,
                      stopName: nameCtrl.text.trim(),
                      stopOrder:
                          int.tryParse(orderCtrl.text.trim()) ?? nextOrder,
                      lat: double.tryParse(latCtrl.text.trim()) ?? 18.5180,
                      lng: double.tryParse(lngCtrl.text.trim()) ?? 73.8410,
                      pickupTime: pickupCtrl.text.trim(),
                      dropTime: dropCtrl.text.trim(),
                    );
                    if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(ok);
                  },
                ),
              ],
            ),
          ),
        );
      },
    );

    if (saved == true && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Route stop added to bus polyline.')),
      );
    }
  }

  Future<void> _openAssignStudentSheet(
    TransitMapViewModel model,
    SchoolBusDetail bus,
  ) async {
    final studentIdCtrl = TextEditingController(text: '1003');
    int? selectedStopId = bus.stops.firstOrNull?.stopId;
    final formKey = GlobalKey<FormState>();

    final saved = await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Assign Student Rider',
      builder: (sheetCtx) {
        return _SheetControllersScope(
          controllers: [studentIdCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Student ID (e.g. 1001, 1002, 1003)',
                      controller: studentIdCtrl,
                      validator:
                          (v) =>
                              int.tryParse((v ?? '').trim()) == null
                                  ? 'Enter a valid student ID'
                                  : null,
                    ),
                    if (bus.stops.isNotEmpty) ...[
                      const SizedBox(height: 12),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: [
                          for (final stop in bus.stops)
                            ChoiceChip(
                              label: Text(
                                'Stop #${stop.stopOrder}: ${stop.stopName}',
                              ),
                              selected: selectedStopId == stop.stopId,
                              onSelected:
                                  (_) => setSheetState(
                                    () => selectedStopId = stop.stopId,
                                  ),
                            ),
                        ],
                      ),
                    ],
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Assign Rider',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final ok = await model.assignStudent(
                          bus.busId,
                          studentId: int.parse(studentIdCtrl.text.trim()),
                          stopId: selectedStopId,
                        );
                        if (sheetCtx.mounted) Navigator.of(sheetCtx).pop(ok);
                      },
                    ),
                  ],
                ),
              );
            },
          ),
        );
      },
    );

    if (saved == true && mounted) {
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text('Student assigned to bus.')));
    }
  }
}

class _SheetControllersScope extends StatefulWidget {
  const _SheetControllersScope({
    required this.controllers,
    required this.child,
  });

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_SheetControllersScope> createState() => _SheetControllersScopeState();
}

class _SheetControllersScopeState extends State<_SheetControllersScope> {
  @override
  void dispose() {
    for (final c in widget.controllers) {
      c.dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => widget.child;
}

String _humanizeRouteStatus(String raw) => switch (raw.trim().toLowerCase()) {
  'on_route' => 'On route',
  'in_transit' => 'In transit',
  'idle' => 'Idle',
  'offline' => 'Offline',
  _ => raw.replaceAll('_', ' '),
};
