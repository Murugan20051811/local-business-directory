export function businessPayload(values) {
  return {
    name: values.name.trim(),
    description: values.description.trim() || null,
    categorySlug: values.categorySlug,
    tags: values.tags.split(",").map((tag) => tag.trim()).filter(Boolean),
    address: {
      street: values.street.trim(),
      city: values.city.trim(),
      state: values.state.trim() || null,
      postalCode: values.postalCode.trim(),
    },
    latitude: Number(values.latitude),
    longitude: Number(values.longitude),
    phone: values.phone.trim() || null,
    email: values.email.trim() || null,
    website: values.website.trim() || null,
    priceRange: Number(values.priceRange),
    hours: values.hours.map((entry) => ({
      ...entry,
      open: entry.closed ? null : entry.open,
      close: entry.closed ? null : entry.close,
    })),
  };
}
