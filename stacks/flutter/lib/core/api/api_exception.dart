/// Structured HTTP error matching the Aya `/api/v1/*` error envelope.
final class ApiException implements Exception {
  const ApiException({
    required this.statusCode,
    required this.code,
    required this.message,
    this.details = const <String, dynamic>{},
  });

  final int statusCode;
  final String code;
  final String message;
  final Map<String, dynamic> details;

  bool get isUnauthorized => statusCode == 401;
  bool get isForbidden => statusCode == 403;
  bool get isNotFound => statusCode == 404;
  bool get isValidation => statusCode == 422;
  bool get isServiceUnavailable => statusCode == 503;

  @override
  String toString() => 'ApiException($statusCode, $code): $message';
}
