import axios from "axios";

export const customerHttp = axios.create({
  baseURL: import.meta.env.VITE_CUSTOMER_API_URL || "http://localhost:8083/api",
  headers: { "Content-Type": "application/json" },
});

export const deliveryHttp = axios.create({
  baseURL: import.meta.env.VITE_DELIVERY_API_URL || "http://localhost:8082/api",
  headers: { "Content-Type": "application/json" },
});
