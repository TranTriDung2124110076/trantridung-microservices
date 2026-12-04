import { useEffect, useState } from "react";
import { customerApi } from "../api/customerApi.js";
import { deliveryApi } from "../api/deliveryApi.js";
import { formatCurrency, getErrorMessage } from "../utils/format.js";

const deliveryStatuses = ["PENDING", "CONFIRMED", "PICKING_UP", "IN_TRANSIT", "DELIVERED", "CANCELLED"];

export default function AdminPage() {
  const [section, setSection] = useState("deliveries");
  const [customers, setCustomers] = useState([]);
  const [services, setServices] = useState([]);
  const [deliveries, setDeliveries] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  async function reload() {
    setLoading(true);
    setError("");
    try {
      const [customerList, serviceList, deliveryList] = await Promise.all([
        customerApi.list(),
        deliveryApi.listServiceTypes(),
        deliveryApi.list(),
      ]);
      setCustomers(customerList);
      setServices(serviceList);
      setDeliveries(deliveryList);
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { reload(); }, []);

  async function runAction(action, successMessage) {
    setError("");
    setNotice("");
    try {
      await action();
      setNotice(successMessage);
      await reload();
      return true;
    } catch (requestError) {
      setError(getErrorMessage(requestError));
      return false;
    }
  }

  return (
    <section className="admin-page">
      <div className="page-title-row">
        <div><p className="eyebrow">TRUNG TÂM ĐIỀU HÀNH</p><h1>Quản trị hệ thống</h1><p className="muted">Theo dõi đơn hàng, khách hàng và danh mục dịch vụ.</p></div>
        <button className="button button-outline" onClick={reload}>↻ Làm mới dữ liệu</button>
      </div>
      <div className="stats-grid">
        <StatCard label="Đơn giao hàng" value={deliveries.length} icon="↗" tone="blue" />
        <StatCard label="Khách hàng" value={customers.length} icon="♙" tone="purple" />
        <StatCard label="Dịch vụ hoạt động" value={services.filter((service) => service.status === "ACTIVE").length} icon="✦" tone="orange" />
      </div>
      {error && <div className="alert alert-error" role="alert">{error}</div>}
      {notice && <div className="alert alert-success" role="status">{notice}</div>}
      <div className="panel admin-panel">
        <div className="tab-bar" role="tablist" aria-label="Khu vực quản trị">
          <button className={section === "deliveries" ? "tab active" : "tab"} onClick={() => setSection("deliveries")}>Đơn giao hàng <span>{deliveries.length}</span></button>
          <button className={section === "customers" ? "tab active" : "tab"} onClick={() => setSection("customers")}>Khách hàng <span>{customers.length}</span></button>
          <button className={section === "services" ? "tab active" : "tab"} onClick={() => setSection("services")}>Loại dịch vụ <span>{services.length}</span></button>
        </div>
        {loading ? <p className="muted panel-empty">Đang tải dữ liệu...</p> : (
          <>
            {section === "deliveries" && <DeliveryTable deliveries={deliveries} runAction={runAction} />}
            {section === "customers" && <CustomerTable customers={customers} runAction={runAction} />}
            {section === "services" && <ServiceTable services={services} runAction={runAction} />}
          </>
        )}
      </div>
    </section>
  );
}

function StatCard({ label, value, icon, tone }) {
  return <article className="stat-card"><span className={`stat-icon ${tone}`}>{icon}</span><div><span>{label}</span><strong>{value}</strong></div><span className="stat-trend">Tổng số</span></article>;
}

function DeliveryTable({ deliveries, runAction }) {
  return (
    <div className="table-scroll">
      <table>
        <thead><tr><th>Mã đơn</th><th>Khách hàng</th><th>Người nhận</th><th>Phí giao</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
        <tbody>
          {deliveries.map((delivery) => (
            <tr key={delivery.id}>
              <td><strong>#{delivery.id}</strong><small>{delivery.deliveryAddress}</small></td>
              <td>KH-{delivery.customerId}</td>
              <td>{delivery.receiverName}<small>{delivery.receiverPhone}</small></td>
              <td>{formatCurrency(delivery.shippingFee)}</td>
              <td><select aria-label={`Trạng thái đơn ${delivery.id}`} value={delivery.status} onChange={(event) => runAction(() => deliveryApi.updateStatus(delivery.id, event.target.value), `Đã cập nhật trạng thái đơn #${delivery.id}.`)}>{deliveryStatuses.map((status) => <option key={status} value={status}>{status}</option>)}</select></td>
              <td><button className="icon-button danger" title="Xóa đơn" onClick={() => window.confirm(`Xóa đơn #${delivery.id}?`) && runAction(() => deliveryApi.remove(delivery.id), `Đã xóa đơn #${delivery.id}.`)}>⌫</button></td>
            </tr>
          ))}
          {deliveries.length === 0 && <EmptyRow columns={6} />}
        </tbody>
      </table>
    </div>
  );
}

function CustomerTable({ customers, runAction }) {
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(emptyCustomer);
  const [saving, setSaving] = useState(false);

  function startEdit(customer) {
    setEditing(customer?.id ?? "new");
    setForm(customer ? { fullName: customer.fullName, phone: customer.phone, email: customer.email, status: customer.status } : emptyCustomer());
  }

  async function submit(event) {
    event.preventDefault();
    setSaving(true);
    const action = editing === "new"
      ? () => customerApi.create(form)
      : () => customerApi.update(editing, form);
    try {
      if (await runAction(action, editing === "new" ? "Đã thêm khách hàng." : "Đã cập nhật khách hàng.")) {
        setEditing(null);
      }
    } finally {
      setSaving(false);
    }
  }

  return (
    <>
      <div className="table-toolbar"><div><h2>Danh sách khách hàng</h2><p>Quản lý thông tin liên hệ và trạng thái tài khoản.</p></div><button className="button button-primary" onClick={() => startEdit(null)}>＋ Thêm khách hàng</button></div>
      {editing !== null && <form className="inline-form" onSubmit={submit}>
        <label>Họ tên<input required maxLength="100" value={form.fullName} onChange={(event) => setForm({ ...form, fullName: event.target.value })} /></label>
        <label>Số điện thoại<input required pattern="(\+84|0)[0-9]{9,10}" value={form.phone} onChange={(event) => setForm({ ...form, phone: event.target.value })} /></label>
        <label>Email<input required type="email" value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} /></label>
        <label>Trạng thái<select value={form.status} onChange={(event) => setForm({ ...form, status: event.target.value })}><option>ACTIVE</option><option>INACTIVE</option></select></label>
        <div className="form-actions"><button className="button button-primary" disabled={saving}>{saving ? "Đang lưu..." : "Lưu"}</button><button type="button" className="button button-outline" onClick={() => setEditing(null)}>Hủy</button></div>
      </form>}
      <div className="table-scroll"><table><thead><tr><th>Khách hàng</th><th>Số điện thoại</th><th>Email</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>
        {customers.map((customer) => <tr key={customer.id}><td><strong>{customer.fullName}</strong><small>KH-{customer.id}</small></td><td>{customer.phone}</td><td>{customer.email}</td><td><span className={`status status-${customer.status.toLowerCase()}`}>{customer.status}</span></td><td className="action-group"><button className="text-button" onClick={() => startEdit(customer)}>Sửa</button><button className="text-button danger-text" onClick={() => window.confirm(`Xóa khách hàng ${customer.fullName}? Các địa chỉ đã lưu cũng sẽ bị xóa.`) && runAction(() => customerApi.remove(customer.id), "Đã xóa khách hàng.")}>Xóa</button></td></tr>)}
        {customers.length === 0 && <EmptyRow columns={5} />}
      </tbody></table></div>
    </>
  );
}

function ServiceTable({ services, runAction }) {
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(emptyService);
  const [saving, setSaving] = useState(false);

  function startEdit(service) {
    setEditing(service?.id ?? "new");
    setForm(service ? { serviceName: service.serviceName, description: service.description || "", basePrice: service.basePrice, status: service.status } : emptyService());
  }

  async function submit(event) {
    event.preventDefault();
    setSaving(true);
    const payload = { ...form, basePrice: Number(form.basePrice) };
    const action = editing === "new"
      ? () => deliveryApi.createServiceType(payload)
      : () => deliveryApi.updateServiceType(editing, payload);
    try {
      if (await runAction(action, editing === "new" ? "Đã thêm loại dịch vụ." : "Đã cập nhật loại dịch vụ.")) {
        setEditing(null);
      }
    } finally {
      setSaving(false);
    }
  }

  return (
    <>
      <div className="table-toolbar"><div><h2>Danh mục giao hàng</h2><p>Cập nhật giá cơ bản và trạng thái dịch vụ.</p></div><button className="button button-primary" onClick={() => startEdit(null)}>＋ Thêm dịch vụ</button></div>
      {editing !== null && <form className="inline-form" onSubmit={submit}>
        <label>Tên dịch vụ<input required maxLength="100" value={form.serviceName} onChange={(event) => setForm({ ...form, serviceName: event.target.value })} /></label>
        <label>Mô tả<input value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} /></label>
        <label>Giá cơ bản (₫)<input type="number" min="0" step="1000" required value={form.basePrice} onChange={(event) => setForm({ ...form, basePrice: event.target.value })} /></label>
        <label>Trạng thái<select value={form.status} onChange={(event) => setForm({ ...form, status: event.target.value })}><option>ACTIVE</option><option>INACTIVE</option></select></label>
        <div className="form-actions"><button className="button button-primary" disabled={saving}>{saving ? "Đang lưu..." : "Lưu"}</button><button type="button" className="button button-outline" onClick={() => setEditing(null)}>Hủy</button></div>
      </form>}
      <div className="table-scroll"><table><thead><tr><th>Dịch vụ</th><th>Mô tả</th><th>Giá cơ bản</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>
        {services.map((service) => <tr key={service.id}><td><strong>{service.serviceName}</strong><small>Mã DV-{service.id}</small></td><td>{service.description || "—"}</td><td>{formatCurrency(service.basePrice)}</td><td><span className={`status status-${service.status.toLowerCase()}`}>{service.status}</span></td><td className="action-group"><button className="text-button" onClick={() => startEdit(service)}>Sửa</button><button className="text-button danger-text" onClick={() => window.confirm(`Xóa dịch vụ "${service.serviceName}"?`) && runAction(() => deliveryApi.removeServiceType(service.id), "Đã xóa loại dịch vụ.")}>Xóa</button></td></tr>)}
        {services.length === 0 && <EmptyRow columns={5} />}
      </tbody></table></div>
    </>
  );
}

function EmptyRow({ columns }) {
  return <tr><td className="empty-row" colSpan={columns}>Chưa có dữ liệu.</td></tr>;
}

function emptyCustomer() {
  return { fullName: "", phone: "", email: "", status: "ACTIVE" };
}

function emptyService() {
  return { serviceName: "", description: "", basePrice: "", status: "ACTIVE" };
}
