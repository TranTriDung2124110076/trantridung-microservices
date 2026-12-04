import { customerHttp } from "./http.js";

export const customerApi = {
  list: () => customerHttp.get("/customers").then(({ data }) => data),
  create: (customer) => customerHttp.post("/customers", customer).then(({ data }) => data),
  update: (id, customer) => customerHttp.put(`/customers/${id}`, customer).then(({ data }) => data),
  remove: (id) => customerHttp.delete(`/customers/${id}`),
  listAddresses: (customerId) =>
    customerHttp.get(`/customers/${customerId}/addresses`).then(({ data }) => data),
  createAddress: (customerId, address) =>
    customerHttp.post(`/customers/${customerId}/addresses`, address).then(({ data }) => data),
  updateAddress: (customerId, addressId, address) =>
    customerHttp.put(`/customers/${customerId}/addresses/${addressId}`, address).then(({ data }) => data),
  removeAddress: (customerId, addressId) =>
    customerHttp.delete(`/customers/${customerId}/addresses/${addressId}`),
};
