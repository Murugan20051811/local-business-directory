const ORDER = ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"];

export function sortedHours(hours) {
  return [...(hours ?? [])].sort((a, b) => ORDER.indexOf(a.day) - ORDER.indexOf(b.day));
}

export function dayLabel(day) {
  return day.charAt(0) + day.slice(1).toLowerCase();
}

export function hoursText(entry) {
  return entry.closed ? "Closed" : `${entry.open} to ${entry.close}`;
}