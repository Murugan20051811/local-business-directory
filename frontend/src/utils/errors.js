/** Turns an axios error into one readable sentence, including field errors from the backend. */
export function errorMessage(error) {
  const data = error?.response?.data;
  if (data?.fieldErrors && Object.keys(data.fieldErrors).length > 0) {
    return Object.values(data.fieldErrors).join(". ");
  }
  if (data?.message) {
    return data.message;
  }
  if (error?.code === "ERR_NETWORK") {
    return "Cannot reach the server. Is the backend running?";
  }
  return error?.message || "Something went wrong";
}