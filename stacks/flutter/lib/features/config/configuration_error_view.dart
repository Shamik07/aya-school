import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

/// Blocking startup screen rendered when required configuration is missing.
class ConfigurationErrorView extends StatelessWidget {
  const ConfigurationErrorView({required this.message, super.key});

  final String message;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Scaffold(
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(24),
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 520),
              child: Card(
                child: Padding(
                  padding: const EdgeInsets.all(24),
                  child: Column(
                    mainAxisSize: MainAxisSize.min,
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      const Align(
                        alignment: Alignment.centerLeft,
                        child: AppStatusBadge(
                          label: 'Configuration Required',
                          tone: AppStatusTone.error,
                          icon: Icons.error_outline,
                        ),
                      ),
                      const SizedBox(height: 16),
                      Text(
                        'Aya cannot start without an API endpoint',
                        style: theme.textTheme.headlineSmall,
                      ),
                      const SizedBox(height: 8),
                      Text(
                        message,
                        style: theme.textTheme.bodyMedium?.copyWith(
                          color: theme.colorScheme.onSurfaceVariant,
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}
