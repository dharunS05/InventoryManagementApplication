/* Frontend integration point. Set these URLs when the authentication API is ready.
   Prefer secure, HttpOnly session cookies; do not put access tokens in localStorage. */
window.EMART_AUTH_CONFIG = window.EMART_AUTH_CONFIG || {
  loginUrl: '',
  signupUrl: '',
  sessionUrl: '',
  logoutUrl: ''
};
