import { useEffect, useMemo, useState } from "react";
import { customerApi } from "../api/customerApi.js";
import { deliveryApi } from "../api/deliveryApi.js";
import { estimateShippingFee, formatAddress, formatCurrency, getErrorMessage } from "../utils/format.js";

const initialForm = {
  customerId: "",
  serviceTypeId: "",
  receiverName: "",
  receiverPhone: "",
  deliveryAddress: "",
  packageDescription: "",
  weight: "",
};

const statusNames = {
  PENDING: "Chờ xác nhận",
  CONFIRMED: "Đã xác nhận",
  PICKING_UP: "Đang lấy hàng",
  IN_TRANSIT: "Đang vận chuyển",
  DELIVERED: "Đã giao",
  CANCELLED: "Đã hủy",
};

export default function DeliveryPage() {
  const [customers, setCustomers] = useState([]);
  const [services, setServices] = useState([]);
  const [addresses, setAddresses] = useState([]);
  const [deliveries, setDeliveries] = useState([]);
  const [form, setForm] = useState(initialForm);
  const [filterCustomerId, setFilterCustomerId] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  async function loadPage() {
    setLoading(true);
    setError("");
    try {
      const [customerList, serviceList, deliveryList] = await Promise.all([
        customerApi.list(),
        deliveryApi.listServiceTypes(),
        deliveryApi.list(),
      ]);
      setCustomers(customerList);
      setServices(serviceList.filter((service) => service.status === "ACTIVE"));
      setDeliveries(deliveryList);
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadPage();
  }, []);

  useEffect(() => {
    if (!form.customerId) {
      setAddresses([]);
      return;
    }
    customerApi.listAddresses(form.customerId)
      .then(setAddresses)
      .catch((requestError) => setError(getErrorMessage(requestError)));
  }, [form.customerId]);

  const selectedService = services.find((service) => String(service.id) === form.serviceTypeId);
  const fee = estimateShippingFee(selectedService?.basePrice, form.weight);
  const visibleDeliveries = useMemo(() => {
    if (!filterCustomerId) return deliveries.slice(0, 6);
    return deliveries.filter((delivery) => String(delivery.customerId) === filterCustomerId);
  }, [deliveries, filterCustomerId]);

  function updateField(event) {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
    setNotice("");
  }

  function chooseAddress(event) {
    const address = addresses.find((item) => String(item.id) === event.target.value);
    setForm((current) => ({
      ...current,
      deliveryAddress: address ? formatAddress(address) : current.deliveryAddress,
    }));
  }

  async function submitDelivery(event) {
    event.preventDefault();
    setSaving(true);
    setError("");
    setNotice("");
    try {
      const created = await deliveryApi.create({
        ...form,
        customerId: Number(form.customerId),
        serviceTypeId: Number(form.serviceTypeId),
        weight: Number(form.weight),
      });
      setDeliveries((current) => [created, ...current]);
      setFilterCustomerId(form.customerId);
      setNotice(`Đã tạo đơn giao hàng #${created.id}. Phí dự kiến: ${formatCurrency(created.shippingFee)}.`);
      setForm((current) => ({ ...initialForm, customerId: current.customerId }));
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setSaving(false);
    }
  }

  return (
    <>
      <section className="hero">
        <div>
          <p className="eyebrow">GỬI HÀNG DỄ DÀNG</p>
          <h1>Mỗi đơn hàng,<br /><span>một hành trình an tâm.</span></h1>
          <p className="hero-copy">Tạo đơn giao hàng nhanh chóng, theo dõi trạng thái minh bạch từ lúc nhận đến khi giao.</p>
          <a className="button button-light" href="#create">Tạo đơn ngay <span aria-hidden="true">↓</span></a>
        </div>
        <div className="hero-art" aria-hidden="true">
          <div className="route-line" />
          <div className="route-pin pin-start">●</div>
          <div className="route-pin pin-end">✦</div>
          <div className="parcel"><span>GH</span></div>
          <div className="floating-card">📦 <span>Đơn hàng an toàn</span><strong>Trên mọi hành trình</strong></div>
        </div>
      </section>

      <section className="content-grid" id="create">
        <article className="panel form-panel">
          <div className="section-heading">
            <div><p className="eyebrow">BẮT ĐẦU GỬI HÀNG</p><h2>Tạo đơn giao hàng</h2></div>
            <span className="step-badge">01 / 03</span>
          </div>
          {error && <div className="alert alert-error" role="alert">{error}</div>}
          {notice && <div className="alert alert-success" role="status">{notice}</div>}
          {loading ? <p className="muted">Đang tải thông tin dịch vụ...</p> : (
            <form onSubmit={submitDelivery}>
              <div className="form-section-title"><span>01</span> Thông tin người gửi và dịch vụ</div>
              <div className="form-row">
                <label>Khách hàng
                  <select name="customerId" value={form.customerId} onChange={updateField} required>
                    <option value="">Chọn khách hàng</option>
                    {customers.filter((customer) => customer.status === "ACTIVE").map((customer) => (
                      <option key={customer.id} value={customer.id}>{customer.fullName} · {customer.phone}</option>
                    ))}
                  </select>
                </label>
                <label>Loại dịch vụ
                  <select name="serviceTypeId" value={form.serviceTypeId} onChange={updateField} required>
                    <option value="">Chọn dịch vụ giao</option>
                    {services.map((service) => (
                      <option key={service.id} value={service.id}>{service.serviceName} · {formatCurrency(service.basePrice)}</option>
                    ))}
                  </select>
                </label>
              </div>
              {addresses.length > 0 && (
                <label>Địa chỉ đã lưu
                  <select defaultValue="" onChange={chooseAddress}>
                    <option value="">Chọn để điền nhanh</option>
                    {addresses.map((address) => (
                      <option key={address.id} value={address.id}>{formatAddress(address)}{address.isDefault ? " · Mặc định" : ""}</option>
                    ))}
                  </select>
                </label>
              )}
              {form.customerId && addresses.length === 0 && (
                <p className="inline-hint">Khách hàng chưa có địa chỉ. Hãy nhập địa chỉ nhận hàng bên dưới.</p>
              )}

              <div className="form-section-title"><span>02</span> Thông tin người nhận</div>
              <div className="form-row">
                <label>Họ tên người nhận
                  <input name="receiverName" value={form.receiverName} onChange={updateField} maxLength="100" required placeholder="Nguyễn Văn A" />
                </label>
                <label>Số điện thoại
                  <input name="receiverPhone" value={form.receiverPhone} onChange={updateField} required pattern="(\+84|0)[0-9]{9,10}" placeholder="0901234567" />
                </label>
              </div>
              <label>Địa chỉ giao hàng
                <input name="deliveryAddress" value={form.deliveryAddress} onChange={updateField} maxLength="255" required placeholder="Số nhà, đường, phường/xã, quận/huyện, tỉnh/thành" />
              </label>

              <div className="form-section-title"><span>03</span> Thông tin kiện hàng</div>
              <div className="form-row">
                <label>Trọng lượng (kg)
                  <input name="weight" type="number" value={form.weight} onChange={updateField} min="0.01" step="0.01" required placeholder="Ví dụ: 2.5" />
                </label>
                <label>Mô tả kiện hàng
                  <input name="packageDescription" value={form.packageDescription} onChange={updateField} placeholder="Quần áo, tài liệu..." />
                </label>
              </div>
              <div className="fee-summary">
                <span>Phí giao hàng tạm tính</span>
                <strong>{fee === null ? "—" : formatCurrency(fee)}</strong>
                <small>Giá dịch vụ + 10.000 ₫ / kg</small>
              </div>
              <button className="button button-primary button-wide" type="submit" disabled={saving || loading}>
                {saving ? "Đang tạo đơn..." : "Tạo đơn giao hàng"} <span aria-hidden="true">→</span>
              </button>
            </form>
          )}
        </article>

        <aside className="side-column">
          <article className="panel info-panel">
            <div className="section-heading"><div><p className="eyebrow">THEO DÕI ĐƠN</p><h2>Đơn gần đây</h2></div><span className="count-pill">{visibleDeliveries.length}</span></div>
            <label className="search-label">Lọc theo mã khách hàng
              <input value={filterCustomerId} onChange={(event) => setFilterCustomerId(event.target.value)} inputMode="numeric" placeholder="Nhập ID khách hàng" />
            </label>
            <div className="delivery-list">
              {visibleDeliveries.length === 0 ? <p className="empty-state">Chưa có đơn giao hàng phù hợp.</p> : visibleDeliveries.map((delivery) => (
                <div className="delivery-card" key={delivery.id}>
                  <div className="delivery-icon">↗</div>
                  <div className="delivery-details">
                    <strong>Đơn #{delivery.id}</strong>
                    <span>{delivery.receiverName} · Khách #{delivery.customerId}</span>
                    <span>{delivery.deliveryAddress}</span>
                  </div>
                  <div className="delivery-meta">
                    <span className={`status status-${delivery.status.toLowerCase()}`}>{statusNames[delivery.status] || delivery.status}</span>
                    <strong>{formatCurrency(delivery.shippingFee)}</strong>
                  </div>
                </div>
              ))}
            </div>
          </article>
          <article className="support-card">
            <span className="support-icon">✦</span>
            <div><p className="eyebrow">CẦN HỖ TRỢ?</p><strong>Chúng tôi luôn sẵn sàng</strong><p>Thông tin đơn hàng được đồng bộ trực tiếp từ hệ thống.</p></div>
          </article>
        </aside>
      </section>
    </>
  );
}
