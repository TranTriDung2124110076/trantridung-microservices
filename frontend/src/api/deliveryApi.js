import { deliveryHttp } from "./http.js";

export const deliveryApi = {
  list: () => deliveryHttp.get("/deliveries").then(({ data }) => data),
  create: (delivery) => deliveryHttp.post("/deliveries", delivery).then(({ data }) => data),
  update: (id, delivery) => deliveryHttp.put(`/deliveries/${id}`, delivery).then(({ data }) => data),
  updateStatus: (id, status) =>
    deliveryHttp.put(`/deliveries/${id}/status`, { status }).then(({ data }) => data),
  remove: (id) => deliveryHttp.delete(`/deliveries/${id}`),
  listServiceTypes: () => deliveryHttp.get("/service-types").then(({ data }) => data),
  createServiceType: (serviceType) =>
    deliveryHttp.post("/service-types", serviceType).then(({ data }) => data),
  updateServiceType: (id, serviceType) =>
    deliveryHttp.put(`/service-types/${id}`, serviceType).then(({ data }) => data),
  removeServiceType: (id) => deliveryHttp.delete(`/service-types/${id}`),
};
