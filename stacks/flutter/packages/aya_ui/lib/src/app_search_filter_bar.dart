import 'package:flutter/material.dart';

/// Material 3 search bar paired with an optional wrap of filter controls.
class AppSearchFilterBar extends StatelessWidget {
  const AppSearchFilterBar({
    this.controller,
    this.hintText = 'Search',
    this.onChanged,
    this.onSubmitted,
    this.onClear,
    this.leading = const Icon(Icons.search),
    this.trailing,
    this.filters = const <Widget>[],
    this.enabled = true,
    super.key,
  });

  final TextEditingController? controller;
  final String hintText;
  final ValueChanged<String>? onChanged;
  final ValueChanged<String>? onSubmitted;
  final VoidCallback? onClear;
  final Widget? leading;
  final Iterable<Widget>? trailing;
  final List<Widget> filters;
  final bool enabled;

  @override
  Widget build(BuildContext context) {
    final searchField =
        trailing != null || controller == null
            ? _buildSearchBar(trailing)
            : ListenableBuilder(
              listenable: controller!,
              builder:
                  (context, _) => _buildSearchBar(
                    controller!.text.isEmpty
                        ? null
                        : [
                          IconButton(
                            tooltip: 'Clear search',
                            onPressed:
                                enabled
                                    ? () {
                                      controller!.clear();
                                      onChanged?.call('');
                                      onClear?.call();
                                    }
                                    : null,
                            icon: const Icon(Icons.close),
                          ),
                        ],
                  ),
            );

    if (filters.isEmpty) return searchField;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      mainAxisSize: MainAxisSize.min,
      children: [
        searchField,
        const SizedBox(height: 12),
        Wrap(spacing: 8, runSpacing: 8, children: filters),
      ],
    );
  }

  Widget _buildSearchBar(Iterable<Widget>? resolvedTrailing) => SearchBar(
    controller: controller,
    hintText: hintText,
    onChanged: onChanged,
    onSubmitted: onSubmitted,
    leading: leading,
    trailing: resolvedTrailing,
    enabled: enabled,
    constraints: const BoxConstraints(minHeight: 48, maxHeight: 56),
  );
}
