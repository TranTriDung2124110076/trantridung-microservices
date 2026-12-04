export function formatCurrency(amount) {
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
    maximumFractionDigits: 0,
  }).format(Number(amount) || 0);
}

export function formatAddress(address) {
  return [address.address, address.ward, address.district, address.city].filter(Boolean).join(", ");
}

export function estimateShippingFee(basePrice, weight) {
  const base = Number(basePrice);
  const kilograms = Number(weight);
  if (!Number.isFinite(base) || !Number.isFinite(kilograms) || base < 0 || kilograms <= 0) {
    return null;
  }
  return base + kilograms * 10000;
}

export function getErrorMessage(error) {
  return error.response?.data?.message || error.message || "Đã xảy ra lỗi. Vui lòng thử lại.";
}
