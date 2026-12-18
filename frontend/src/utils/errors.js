/** Turns an axios error into one readable sentence, including field errors from the backend. */
export function errorMessage(error) {
  const data = error?.response?.data;
  if (data?.fieldErrors && Object.keys(data.fieldErrors).length > 0) {
    return Object.values(data.fieldErrors).join(". ");
  }
  if (error?.response?.status === 401 && error.config?.headers?.Authorization) {
    return "Your session has expired. Please sign in again.";
  }
  if (data?.message) {
    return data.message;
  }
  if (error?.response?.status === 503 && data?.database === "DOWN") {
    return "The service is temporarily unavailable because the database cannot be reached.";
  }
  if (error?.code === "ERR_NETWORK") {
    return "Cannot reach the server. Is the backend running?";
  }
  return error?.message || "Something went wrong";
}