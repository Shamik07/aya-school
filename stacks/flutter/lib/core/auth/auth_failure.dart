enum AuthFailureReason {
  invalidCredentials,
  userBlocked,
  sessionExpired,
  forbiddenContext,
  networkError,
}

final class AuthFailure implements Exception {
  const AuthFailure(this.reason, {this.message, this.schoolContact});

  final AuthFailureReason reason;
  final String? message;
  final String? schoolContact;

  @override
  String toString() =>
      'AuthFailure($reason${message == null ? '' : ': $message'})';
}
