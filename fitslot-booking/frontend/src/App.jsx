import { useEffect, useMemo, useState } from "react";
import {
  cancelBooking,
  checkInBooking,
  createBooking,
  fetchBookingDetail,
  fetchBookings,
  fetchHealth,
  fetchMonthlyReport,
  fetchTrainers,
  rescheduleBooking,
} from "./api/bookingsApi";

const STATUS_LABELS = {
  BOOKED: "Đã đặt",
  CHECKED_IN: "Đã đến tập",
  CANCELLED: "Đã huỷ",
};

const CATEGORY_LABELS = {
  YOGA: "Yoga",
  BOXING: "Boxing",
  FITNESS: "Thể hình",
};

const CANCELLED_BY_LABELS = {
  MEMBER: "Học viên",
  GYM: "Phòng tập",
};

const PAGE_SIZE_OPTIONS = [10, 15, 20, 0];

const ERROR_MESSAGES_VI = {
  "memberName is required": "Vui lòng nhập tên học viên.",
  "trainerId is required": "Vui lòng chọn huấn luyện viên.",
  "Trainer not found": "Không tìm thấy huấn luyện viên.",
  "Booking not found": "Không tìm thấy buổi tập.",
  "sessionDate must be a valid YYYY-MM-DD date":
    "Ngày tập không hợp lệ (định dạng YYYY-MM-DD).",
  "sessionDate is not a valid calendar date":
    "Ngày tập không tồn tại trên lịch.",
  "sessionDate cannot be in the past":
    "Ngày tập không được nhỏ hơn ngày hiện tại của hệ thống.",
  "startTime must be a valid HH:mm time":
    "Giờ bắt đầu không hợp lệ (định dạng HH:mm).",
  "startTime is not a valid time": "Giờ bắt đầu không hợp lệ.",
  "startTime must start on the hour or half hour":
    "Giờ bắt đầu phải là phút 00 hoặc 30.",
  "newDate must be a valid YYYY-MM-DD date":
    "Ngày tập mới không hợp lệ (định dạng YYYY-MM-DD).",
  "newDate is not a valid calendar date":
    "Ngày tập mới không tồn tại trên lịch.",
  "newDate must be after today":
    "Ngày tập mới phải sau ngày hiện tại của hệ thống.",
  "newDate must be within 7 days of the current session date":
    "Ngày tập mới chỉ được cách ngày tập hiện tại tối đa 7 ngày.",
  "newStartTime must be a valid HH:mm time":
    "Giờ bắt đầu mới không hợp lệ (định dạng HH:mm).",
  "newStartTime is not a valid time": "Giờ bắt đầu mới không hợp lệ.",
  "newStartTime must start on the hour or half hour":
    "Giờ bắt đầu mới phải là phút 00 hoặc 30.",
  "The session must start at 06:00 or later and end by 22:00":
    "Buổi tập phải bắt đầu từ 06:00 trở đi và kết thúc không muộn hơn 22:00.",
  "The trainer already has a session at this time":
    "Huấn luyện viên đã có lịch tập trùng khung giờ này.",
  "Invalid status filter": "Bộ lọc trạng thái không hợp lệ.",
  "Invalid category filter": "Bộ lọc loại lớp không hợp lệ.",
  "Only BOOKED sessions can be checked in":
    "Chỉ buổi tập ở trạng thái Đã đặt mới có thể check-in.",
  "Check-in is only allowed on the session date":
    "Chỉ được phép check-in đúng vào ngày tập của buổi.",
  "Only BOOKED sessions can be rescheduled":
    "Chỉ buổi tập ở trạng thái Đã đặt mới có thể đổi lịch.",
  "Sessions today or in the past cannot be rescheduled":
    "Không thể đổi lịch buổi tập diễn ra hôm nay hoặc đã qua ngày.",
  "The new date and start time must differ from the current session":
    "Ngày và giờ tập mới phải khác với lịch hiện tại.",
  "A session can be rescheduled at most twice":
    "Mỗi buổi tập chỉ được phép đổi lịch tối đa 2 lần.",
  "Only BOOKED sessions can be cancelled":
    "Chỉ buổi tập ở trạng thái Đã đặt mới có thể hủy.",
  "cancelledBy is required": "Vui lòng chọn bên yêu cầu hủy buổi.",
  "cancelledBy must be MEMBER or GYM":
    "Bên yêu cầu hủy phải là Học viên hoặc Phòng tập.",
  "month must be in YYYY-MM format":
    "Vui lòng chọn tháng báo cáo hợp lệ (định dạng YYYY-MM).",
  "month is not a valid calendar month": "Tháng báo cáo không hợp lệ.",
  "Invalid JSON payload": "Dữ liệu gửi lên không đúng định dạng.",
};

function translateError(rawMessage) {
  if (!rawMessage) {
    return "Đã xảy ra lỗi không xác định. Vui lòng thử lại.";
  }
  const trimmed = String(rawMessage).trim();
  if (ERROR_MESSAGES_VI[trimmed]) {
    return ERROR_MESSAGES_VI[trimmed];
  }
  if (
    trimmed.toLowerCase().includes("failed to fetch") ||
    trimmed.toLowerCase().includes("networkerror")
  ) {
    return "Không thể kết nối đến máy chủ. Vui lòng kiểm tra Backend đang hoạt động.";
  }
  if (/^Request failed \(\d+\)$/.test(trimmed)) {
    return `Yêu cầu thất bại (${trimmed.replace(/[^\d]/g, "")}). Vui lòng thử lại.`;
  }
  return trimmed;
}

function normalizeSearchText(value) {
  return String(value || "")
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "")
    .replace(/đ/g, "d")
    .replace(/Đ/g, "D")
    .toLowerCase()
    .trim();
}

const money = (value) => `${Number(value || 0).toLocaleString("vi-VN")} VND`;
const moneyShort = (value) => `${Number(value || 0).toLocaleString("vi-VN")} ₫`;

function addDaysToIsoDate(isoDate, days) {
  if (!isoDate || !/^\d{4}-\d{2}-\d{2}$/.test(isoDate)) {
    return "";
  }
  const [year, month, day] = isoDate.split("-").map(Number);
  const utcDate = new Date(Date.UTC(year, month - 1, day + days));
  return utcDate.toISOString().slice(0, 10);
}

function computeEndTime(startTime, sessionMinutes) {
  if (!startTime || !/^\d{2}:\d{2}$/.test(startTime) || !sessionMinutes) {
    return null;
  }
  const [hours, minutes] = startTime.split(":").map(Number);
  const totalMinutes = hours * 60 + minutes + Number(sessionMinutes);
  const endHours = Math.floor(totalMinutes / 60);
  const endMins = totalMinutes % 60;
  return `${String(endHours).padStart(2, "0")}:${String(endMins).padStart(2, "0")}`;
}

function estimateRescheduleRate(newStartTime) {
  if (!newStartTime || !/^\d{2}:\d{2}$/.test(newStartTime)) {
    return null;
  }
  if (newStartTime < "12:00") return 10;
  if (newStartTime < "17:00") return 20;
  return 30;
}

export default function App() {
  const [today, setToday] = useState("");
  const [trainers, setTrainers] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [busyKey, setBusyKey] = useState(null);

  // Unified modal state: null | { type: "create" | "reschedule" | "cancel" | "history", booking?: object }
  const [activeModal, setActiveModal] = useState(null);

  const [form, setForm] = useState({
    trainerId: "",
    memberName: "",
    sessionDate: "",
    startTime: "09:00",
  });

  // Filters, Search & Pagination state
  const [filters, setFilters] = useState({ status: "", category: "" });
  const [searchQuery, setSearchQuery] = useState("");
  const [currentPage, setCurrentPage] = useState(1);
  const [pageSize, setPageSize] = useState(10);

  const [banner, setBanner] = useState(null);

  function showNotification(type, text) {
    setBanner({ id: Date.now() + Math.random(), type, text });
  }

  useEffect(() => {
    if (!banner) return;
    const timer = setTimeout(() => {
      setBanner(null);
    }, 5000);
    return () => clearTimeout(timer);
  }, [banner?.id]);

  const [rescheduleInputs, setRescheduleInputs] = useState({});
  const [cancelByInputs, setCancelByInputs] = useState({});
  const [historyData, setHistoryData] = useState({
    bookingId: null,
    history: [],
    loading: false,
  });

  const [reportMonth, setReportMonth] = useState("");
  const [report, setReport] = useState(null);

  async function refreshReportQuietly(monthToFetch) {
    if (!monthToFetch || !/^\d{4}-\d{2}$/.test(monthToFetch)) {
      return;
    }
    try {
      const data = await fetchMonthlyReport(monthToFetch);
      setReport(data);
    } catch {
      // Keep current report state untouched during background refresh
    }
  }

  async function refreshList(nextFilters = filters) {
    try {
      const [healthData, bookingsData] = await Promise.all([
        fetchHealth(),
        fetchBookings(nextFilters),
      ]);
      const systemToday = healthData.today || "";
      setToday(systemToday);
      setBookings(bookingsData.bookings || []);

      if (systemToday) {
        setForm((prev) => ({
          ...prev,
          sessionDate: prev.sessionDate || addDaysToIsoDate(systemToday, 2),
        }));
        setReportMonth((prev) => prev || systemToday.slice(0, 7));
      }
      return systemToday;
    } catch (err) {
      showNotification("err", translateError(err.message));
      return "";
    } finally {
      setIsLoading(false);
    }
  }

  useEffect(() => {
    let mounted = true;
    async function init() {
      const systemToday = await refreshList({ status: "", category: "" });
      try {
        const trainerData = await fetchTrainers();
        if (!mounted) return;
        const loadedTrainers = trainerData.trainers || [];
        setTrainers(loadedTrainers);
        if (loadedTrainers.length > 0) {
          setForm((prev) => ({
            ...prev,
            trainerId: prev.trainerId || String(loadedTrainers[0].id),
          }));
        }
      } catch (err) {
        if (mounted) {
          showNotification("err", translateError(err.message));
        }
      }

      if (mounted && systemToday) {
        await refreshReportQuietly(systemToday.slice(0, 7));
      }
    }
    init();
    return () => {
      mounted = false;
    };
  }, []);

  // Close active modal with Escape key
  useEffect(() => {
    if (!activeModal) return;
    function handleKeyDown(event) {
      if (event.key === "Escape") {
        setActiveModal(null);
      }
    }
    window.addEventListener("keydown", handleKeyDown);
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [activeModal]);

  // Client-side search by member name (accent-insensitive)
  const visibleBookings = useMemo(() => {
    const keyword = normalizeSearchText(searchQuery);
    if (!keyword) return bookings;
    return bookings.filter((item) =>
      normalizeSearchText(item.memberName).includes(keyword)
    );
  }, [bookings, searchQuery]);

  // Pagination derived values
  const effectivePageSize =
    pageSize === 0 ? Math.max(visibleBookings.length, 1) : pageSize;
  const totalPages = Math.max(1, Math.ceil(visibleBookings.length / effectivePageSize));
  const safePage = Math.min(currentPage, totalPages);

  useEffect(() => {
    if (currentPage > totalPages) {
      setCurrentPage(totalPages);
    }
  }, [currentPage, totalPages]);

  const paginatedBookings = useMemo(() => {
    if (pageSize === 0) return visibleBookings;
    const startIndex = (safePage - 1) * pageSize;
    return visibleBookings.slice(startIndex, startIndex + pageSize);
  }, [visibleBookings, safePage, pageSize]);

  const pageRangeStart =
    visibleBookings.length === 0 ? 0 : (safePage - 1) * effectivePageSize + 1;
  const pageRangeEnd =
    pageSize === 0
      ? visibleBookings.length
      : Math.min(safePage * pageSize, visibleBookings.length);

  const selectedTrainer = useMemo(
    () => trainers.find((item) => String(item.id) === String(form.trainerId)) || null,
    [trainers, form.trainerId]
  );

  const previewEndTime = useMemo(
    () => computeEndTime(form.startTime, selectedTrainer?.sessionMinutes),
    [form.startTime, selectedTrainer]
  );

  const summaryStats = useMemo(() => {
    let bookedCount = 0;
    let checkedInCount = 0;
    let cancelledCount = 0;
    let todayBookedCount = 0;
    let overdueBookedCount = 0;

    for (const item of visibleBookings) {
      if (item.status === "BOOKED") {
        bookedCount += 1;
        if (today && item.sessionDate === today) {
          todayBookedCount += 1;
        } else if (today && item.sessionDate < today) {
          overdueBookedCount += 1;
        }
      } else if (item.status === "CHECKED_IN") {
        checkedInCount += 1;
      } else if (item.status === "CANCELLED") {
        cancelledCount += 1;
      }
    }

    return {
      total: visibleBookings.length,
      bookedCount,
      checkedInCount,
      cancelledCount,
      todayBookedCount,
      overdueBookedCount,
    };
  }, [visibleBookings, today]);

  const reportTotals = useMemo(() => {
    if (!report || !Array.isArray(report.categories)) {
      return { checkedInCount: 0, cancelledCount: 0, revenue: 0 };
    }
    return report.categories.reduce(
      (acc, row) => ({
        checkedInCount: acc.checkedInCount + Number(row.checkedInCount || 0),
        cancelledCount: acc.cancelledCount + Number(row.cancelledCount || 0),
        revenue: acc.revenue + Number(row.revenue || 0),
      }),
      { checkedInCount: 0, cancelledCount: 0, revenue: 0 }
    );
  }, [report]);

  async function syncAfterMutation() {
    await refreshList();
    if (report?.month) {
      await refreshReportQuietly(report.month);
    }
  }

  function closeModal() {
    setActiveModal(null);
  }

  function openCreateModal() {
    setActiveModal({ type: "create" });
  }

  function openRescheduleModal(booking) {
    setRescheduleInputs((prev) => {
      if (prev[booking.id]) {
        return prev;
      }
      const baseDate =
        today && booking.sessionDate <= today ? today : booking.sessionDate;
      return {
        ...prev,
        [booking.id]: {
          newDate: addDaysToIsoDate(baseDate, 1),
          newStartTime: booking.startTime || "09:00",
        },
      };
    });
    setActiveModal({ type: "reschedule", booking });
  }

  function openCancelModal(booking) {
    setCancelByInputs((prev) => ({
      ...prev,
      [booking.id]: prev[booking.id] || "MEMBER",
    }));
    setActiveModal({ type: "cancel", booking });
  }

  async function openHistoryModal(booking) {
    setActiveModal({ type: "history", booking });
    setHistoryData({ bookingId: booking.id, history: [], loading: true });
    try {
      const data = await fetchBookingDetail(booking.id);
      setHistoryData({
        bookingId: booking.id,
        history: data.history || [],
        loading: false,
      });
    } catch (err) {
      const viError = translateError(err.message);
      setHistoryData({ bookingId: booking.id, history: [], loading: false });
      showNotification("err", viError);
    }
  }

  async function handleCreate(event) {
    event.preventDefault();
    setBusyKey("create");
    try {
      const payload = {
        ...form,
        trainerId: form.trainerId ? Number(form.trainerId) : null,
      };
      const data = await createBooking(payload);
      showNotification(
        "ok",
        `Đã đặt buổi #${data.booking.id} cho học viên ${data.booking.memberName} (${data.booking.sessionDate} · ${data.booking.startTime})`
      );
      setForm((prev) => ({
        ...prev,
        memberName: "",
      }));
      closeModal();
      await syncAfterMutation();
    } catch (err) {
      showNotification("err", translateError(err.message));
    } finally {
      setBusyKey(null);
    }
  }

  function changeFilter(field, value) {
    const next = { ...filters, [field]: value };
    setFilters(next);
    setCurrentPage(1);
    refreshList(next);
  }

  function resetFilters() {
    const cleared = { status: "", category: "" };
    setFilters(cleared);
    setSearchQuery("");
    setCurrentPage(1);
    refreshList(cleared);
  }

  function handleSearchChange(value) {
    setSearchQuery(value);
    setCurrentPage(1);
  }

  function changePage(nextPage) {
    const clamped = Math.max(1, Math.min(nextPage, totalPages));
    setCurrentPage(clamped);
  }

  function changePageSize(nextSize) {
    setPageSize(Number(nextSize));
    setCurrentPage(1);
  }

  async function handleCheckIn(booking) {
    setBusyKey(`checkin-${booking.id}`);
    try {
      const data = await checkInBooking(booking.id);
      showNotification(
        "ok",
        `Đã check-in buổi #${data.booking.id} (${data.booking.memberName})`
      );
      await syncAfterMutation();
    } catch (err) {
      showNotification("err", translateError(err.message));
    } finally {
      setBusyKey(null);
    }
  }

  function changeRescheduleInput(bookingId, field, value) {
    setRescheduleInputs((prev) => ({
      ...prev,
      [bookingId]: {
        newDate: "",
        newStartTime: "",
        ...(prev[bookingId] || {}),
        [field]: value,
      },
    }));
  }

  async function handleReschedule(event) {
    event.preventDefault();
    const booking = activeModal?.booking;
    if (!booking) return;
    const input = rescheduleInputs[booking.id] || { newDate: "", newStartTime: "" };
    setBusyKey(`reschedule-${booking.id}`);
    try {
      const data = await rescheduleBooking(booking.id, {
        newDate: input.newDate,
        newStartTime: input.newStartTime,
      });
      showNotification(
        "ok",
        `Đã đổi lịch buổi #${data.booking.id} sang ${data.booking.sessionDate} ${data.booking.startTime}, phí lần đổi này: ${money(data.fee)}`
      );
      closeModal();
      await syncAfterMutation();
    } catch (err) {
      showNotification("err", translateError(err.message));
    } finally {
      setBusyKey(null);
    }
  }

  async function handleCancel(event) {
    event.preventDefault();
    const booking = activeModal?.booking;
    if (!booking) return;
    const cancelledBy = cancelByInputs[booking.id] || "MEMBER";
    setBusyKey(`cancel-${booking.id}`);
    try {
      const data = await cancelBooking(booking.id, cancelledBy);
      showNotification(
        "ok",
        `Đã hủy buổi #${data.booking.id} (${CANCELLED_BY_LABELS[data.booking.cancelledBy] || data.booking.cancelledBy}) · Phí phạt: ${money(data.booking.cancelFee)} · Tiền hoàn: ${money(data.booking.refundAmount)}`
      );
      closeModal();
      await syncAfterMutation();
    } catch (err) {
      showNotification("err", translateError(err.message));
    } finally {
      setBusyKey(null);
    }
  }

  async function handleViewReport(event) {
    if (event) event.preventDefault();
    setBusyKey("report");
    try {
      const data = await fetchMonthlyReport(reportMonth);
      setReport(data);
    } catch (err) {
      setReport(null);
      showNotification("err", translateError(err.message));
    } finally {
      setBusyKey(null);
    }
  }

  const hasActiveFilters = Boolean(
    filters.status || filters.category || searchQuery.trim()
  );

  const pageNumbers = useMemo(() => {
    const pages = [];
    for (let i = 1; i <= totalPages; i += 1) {
      pages.push(i);
    }
    return pages;
  }, [totalPages]);

  const modalBooking = activeModal?.booking || null;
  const activeRescheduleInput = modalBooking
    ? rescheduleInputs[modalBooking.id] || { newDate: "", newStartTime: "" }
    : { newDate: "", newStartTime: "" };
  const activeRatePreview = estimateRescheduleRate(activeRescheduleInput.newStartTime);

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="brand-block">
          <div className="brand-logo" aria-hidden="true">FS</div>
          <div>
            <h1>FitSlot Booking</h1>
            <p className="subtitle">
              Quản lý lịch tập cá nhân, đổi lịch, hoàn phí &amp; báo cáo doanh thu phòng tập
            </p>
          </div>
        </div>
        <div className="system-badges">
          <div className="sys-pill">
            <span className="status-dot" />
            <span>Ngày hệ thống:</span>
            <strong>{today || "Đang tải..."}</strong>
          </div>
          <div className="sys-pill muted">
            <span>Giờ mở cửa:</span>
            <strong>06:00 – 22:00</strong>
          </div>
          <button
            type="button"
            className="btn btn-primary"
            onClick={openCreateModal}
          >
            + Đặt buổi tập mới
          </button>
        </div>
      </header>

      {banner && (
        <div className="toast-container" role="alert" aria-live="polite">
          <div key={banner.id} className={`toast-modal ${banner.type}`}>
            <div className="toast-icon" aria-hidden="true">
              {banner.type === "ok" ? "✓" : "!"}
            </div>
            <div className="toast-body">
              <div className="toast-title">
                {banner.type === "ok" ? "Thành công" : "Thông báo lỗi"}
              </div>
              <div className="toast-text">{banner.text}</div>
            </div>
            <button
              type="button"
              className="toast-close"
              aria-label="Đóng thông báo"
              onClick={() => setBanner(null)}
            >
              ×
            </button>
            <div className="toast-progress" />
          </div>
        </div>
      )}

      <section className="kpi-grid" aria-label="Tổng quan danh sách">
        <div className="kpi-card">
          <span className="kpi-label">Buổi tập đang hiển thị</span>
          <strong className="kpi-value">{summaryStats.total}</strong>
          <span className="kpi-hint">
            {hasActiveFilters ? "Theo bộ lọc đang chọn" : "Toàn bộ danh sách hệ thống"}
          </span>
        </div>
        <div className="kpi-card accent-teal">
          <span className="kpi-label">Chờ check-in hôm nay</span>
          <strong className="kpi-value">{summaryStats.todayBookedCount}</strong>
          <span className="kpi-hint">
            {today
              ? `Ngày ${today} (${summaryStats.bookedCount} buổi Đã đặt)`
              : "Đang đồng bộ ngày hệ thống"}
          </span>
        </div>
        <div className="kpi-card accent-emerald">
          <span className="kpi-label">Đã đến tập (Checked-in)</span>
          <strong className="kpi-value">{summaryStats.checkedInCount}</strong>
          <span className="kpi-hint">Ghi nhận doanh thu buổi tập</span>
        </div>
        <div className="kpi-card accent-amber">
          <span className="kpi-label">Đã huỷ / Quá ngày chưa đến</span>
          <strong className="kpi-value">
            {summaryStats.cancelledCount}
            {summaryStats.overdueBookedCount > 0 ? ` (+${summaryStats.overdueBookedCount})` : ""}
          </strong>
          <span className="kpi-hint">
            {summaryStats.overdueBookedCount > 0
              ? `${summaryStats.overdueBookedCount} buổi quá ngày chưa xử lý vắng mặt`
              : "Không có buổi tồn đọng quá ngày"}
          </span>
        </div>
      </section>

      <section className="card section-gap">
        <div className="card-header list-header">
          <div>
            <h2>Danh sách buổi tập</h2>
            <p className="card-desc">
              Sắp xếp tăng dần theo ngày tập, giờ bắt đầu và mã buổi · Bấm Đổi lịch, Hủy hoặc Lịch sử để mở hộp thoại thao tác
            </p>
          </div>

          <div className="filter-bar">
            <div className="filter-group">
              <label htmlFor="filter-search" className="sr-only">
                Tìm kiếm theo tên học viên
              </label>
              <input
                id="filter-search"
                type="search"
                className="search-input"
                placeholder="Tìm theo tên học viên..."
                value={searchQuery}
                onChange={(e) => handleSearchChange(e.target.value)}
              />

              <label htmlFor="filter-status" className="sr-only">
                Lọc trạng thái
              </label>
              <select
                id="filter-status"
                value={filters.status}
                onChange={(e) => changeFilter("status", e.target.value)}
              >
                <option value="">Tất cả trạng thái</option>
                {Object.entries(STATUS_LABELS).map(([value, label]) => (
                  <option key={value} value={value}>
                    {label}
                  </option>
                ))}
              </select>

              <label htmlFor="filter-category" className="sr-only">
                Lọc loại lớp
              </label>
              <select
                id="filter-category"
                value={filters.category}
                onChange={(e) => changeFilter("category", e.target.value)}
              >
                <option value="">Tất cả loại lớp</option>
                {Object.entries(CATEGORY_LABELS).map(([value, label]) => (
                  <option key={value} value={value}>
                    {label}
                  </option>
                ))}
              </select>

              {hasActiveFilters && (
                <button type="button" className="btn btn-ghost" onClick={resetFilters}>
                  Xoá lọc
                </button>
              )}

              <button
                type="button"
                className="btn btn-outline"
                onClick={() => refreshList()}
                title="Tải lại danh sách từ máy chủ"
              >
                Làm mới
              </button>
            </div>
          </div>
        </div>

        <div
          className="table-wrap bookings-table-wrap"
          style={
            pageSize !== 0
              ? { height: `${40 + pageSize * 64}px` }
              : undefined
          }
        >
          <table className="data-table bookings-table">
            <colgroup>
              <col style={{ width: "3.6%" }} />
              <col style={{ width: "9.8%" }} />
              <col style={{ width: "6.2%" }} />
              <col style={{ width: "9.4%" }} />
              <col style={{ width: "7.5%" }} />
              <col style={{ width: "7.1%" }} />
              <col style={{ width: "6.5%" }} />
              <col style={{ width: "6.8%" }} />
              <col style={{ width: "6.1%" }} />
              <col style={{ width: "6.4%" }} />
              <col style={{ width: "8.4%" }} />
              <col style={{ width: "22.2%" }} />
            </colgroup>
            <thead>
              <tr>
                <th>ID</th>
                <th>Huấn luyện viên</th>
                <th>Loại</th>
                <th>Học viên</th>
                <th>Ngày</th>
                <th>Giờ</th>
                <th className="num">Giá buổi</th>
                <th className="num">Phí đổi lịch</th>
                <th className="num">Phí hủy</th>
                <th className="num">Tiền hoàn</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {isLoading ? (
                <tr>
                  <td colSpan={12} className="empty-cell">
                    Đang tải dữ liệu buổi tập từ máy chủ...
                  </td>
                </tr>
              ) : paginatedBookings.length === 0 ? (
                <tr>
                  <td colSpan={12} className="empty-cell">
                    Không có buổi tập nào khớp với bộ lọc hiện tại.
                  </td>
                </tr>
              ) : (
                paginatedBookings.map((booking) => {
                  const isToday = Boolean(today && booking.sessionDate === today);
                  const isPastBooked = Boolean(
                    today && booking.status === "BOOKED" && booking.sessionDate < today
                  );
                  const isEligibleCheckIn = booking.status === "BOOKED" && isToday;
                  const isCancelled = booking.status === "CANCELLED";

                  return (
                    <tr
                      key={booking.id}
                      className={isToday && booking.status === "BOOKED" ? "row-today" : ""}
                    >
                      <td className="id-cell">#{booking.id}</td>
                      <td>
                        <div className="cell-primary">{booking.trainer?.name}</div>
                        <div className="cell-sub">{booking.trainer?.sessionMinutes} phút</div>
                      </td>
                      <td>
                        <span
                          className={`cat-badge cat-${booking.trainer?.category?.toLowerCase()}`}
                        >
                          {CATEGORY_LABELS[booking.trainer?.category] ||
                            booking.trainer?.category}
                        </span>
                      </td>
                      <td className="member-cell">
                        <div className="cell-primary">{booking.memberName}</div>
                      </td>
                      <td className="nowrap">
                        <div className="cell-primary">{booking.sessionDate}</div>
                        {isToday && <span className="date-tag today-tag">Hôm nay</span>}
                        {isPastBooked && (
                          <span className="date-tag overdue-tag">Quá ngày</span>
                        )}
                      </td>
                      <td className="nowrap time-cell">
                        {booking.startTime}–{booking.endTime}
                      </td>
                      <td className="num">{moneyShort(booking.price)}</td>
                      <td className={`num ${booking.rescheduleFee > 0 ? "fee-pos" : "muted-num"}`}>
                        <div>{moneyShort(booking.rescheduleFee)}</div>
                        {booking.rescheduleCount > 0 && (
                          <div className="cell-sub">Đổi {booking.rescheduleCount}/2 lần</div>
                        )}
                      </td>
                      <td className={`num ${booking.cancelFee > 0 ? "fee-warn" : "muted-num"}`}>
                        {moneyShort(booking.cancelFee)}
                      </td>
                      <td className={`num ${booking.refundAmount > 0 ? "fee-refund" : "muted-num"}`}>
                        {moneyShort(booking.refundAmount)}
                      </td>
                      <td>
                        <span className={`status-badge status-${booking.status?.toLowerCase()}`}>
                          {STATUS_LABELS[booking.status] || booking.status}
                        </span>
                        {booking.status === "CANCELLED" && booking.cancelledBy && (
                          <div className="cell-sub">
                            Bởi {CANCELLED_BY_LABELS[booking.cancelledBy] || booking.cancelledBy}
                            {booking.cancelledDate ? ` · ${booking.cancelledDate}` : ""}
                          </div>
                        )}
                      </td>
                      <td className="actions-cell">
                        <div className="row-actions">
                          <button
                            type="button"
                            className={`btn btn-xs ${
                              isEligibleCheckIn ? "btn-primary" : "btn-soft"
                            }`}
                            disabled={isCancelled || busyKey === `checkin-${booking.id}`}
                            title={
                              isCancelled ? "Buổi tập đã huỷ, không thể check-in" : undefined
                            }
                            onClick={() => handleCheckIn(booking)}
                          >
                            Check-in
                          </button>
                          <button
                            type="button"
                            className="btn btn-xs btn-outline"
                            disabled={isCancelled}
                            title={
                              isCancelled ? "Buổi tập đã huỷ, không thể đổi lịch" : undefined
                            }
                            onClick={() => openRescheduleModal(booking)}
                          >
                            Đổi lịch
                          </button>
                          <button
                            type="button"
                            className="btn btn-xs btn-outline-danger"
                            disabled={isCancelled}
                            title={
                              isCancelled ? "Buổi tập đã được huỷ trước đó" : undefined
                            }
                            onClick={() => openCancelModal(booking)}
                          >
                            Hủy
                          </button>
                          <button
                            type="button"
                            className="btn btn-xs btn-ghost"
                            onClick={() => openHistoryModal(booking)}
                          >
                            Lịch sử
                            {booking.rescheduleCount > 0 ? ` (${booking.rescheduleCount})` : ""}
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>

        <div className="pagination-bar" aria-label="Phân trang danh sách buổi tập">
          <div className="pagination-info">
            Hiển thị{" "}
            <strong>
              {pageRangeStart}–{pageRangeEnd}
            </strong>{" "}
            trên tổng <strong>{visibleBookings.length}</strong> buổi tập
          </div>

          <div className="pagination-right">
            <label className="page-size-control">
              <span>Hiển thị:</span>
              <select
                className="page-size-select"
                value={pageSize}
                onChange={(e) => changePageSize(e.target.value)}
              >
                {PAGE_SIZE_OPTIONS.map((size) => (
                  <option key={size} value={size}>
                    {size === 0 ? "Tất cả" : `${size} dòng / trang`}
                  </option>
                ))}
              </select>
            </label>

            {pageSize !== 0 && totalPages > 1 && (
              <div className="pagination-controls">
                <button
                  type="button"
                  className="page-btn"
                  disabled={safePage <= 1}
                  onClick={() => changePage(safePage - 1)}
                >
                  ‹ Trước
                </button>
                {pageNumbers.map((page) => (
                  <button
                    key={page}
                    type="button"
                    className={`page-btn ${page === safePage ? "active" : ""}`}
                    aria-current={page === safePage ? "page" : undefined}
                    onClick={() => changePage(page)}
                  >
                    {page}
                  </button>
                ))}
                <button
                  type="button"
                  className="page-btn"
                  disabled={safePage >= totalPages}
                  onClick={() => changePage(safePage + 1)}
                >
                  Sau ›
                </button>
              </div>
            )}
          </div>
        </div>
      </section>

      <section className="card">
        <div className="card-header list-header">
          <div>
            <h2>Báo cáo tháng</h2>
            <p className="card-desc">
              Thống kê số buổi đã tập, bị hủy và doanh thu thực thu theo 3 nhóm lớp (không tính buổi đang ở trạng thái Đã đặt)
            </p>
          </div>

          <form className="report-controls-inline" onSubmit={handleViewReport}>
            <label htmlFor="report-month-input" className="sr-only">
              Tháng báo cáo
            </label>
            <input
              id="report-month-input"
              type="month"
              value={reportMonth}
              onChange={(e) => setReportMonth(e.target.value)}
            />
            <button type="submit" className="btn btn-primary" disabled={busyKey === "report"}>
              {busyKey === "report" ? "Đang tải..." : "Xem báo cáo"}
            </button>
          </form>
        </div>

        {report ? (
          <div className="report-table-wrap">
            <div className="report-caption">
              Kỳ báo cáo: <strong>{report.month}</strong>
            </div>
            <div className="table-wrap">
              <table className="data-table report-table">
                <thead>
                  <tr>
                    <th>Loại lớp</th>
                    <th className="num">Đã tập</th>
                    <th className="num">Bị hủy</th>
                    <th className="num">Doanh thu</th>
                  </tr>
                </thead>
                <tbody>
                  {report.categories.map((row) => (
                    <tr key={row.category}>
                      <td>
                        <span className={`cat-badge cat-${row.category?.toLowerCase()}`}>
                          {CATEGORY_LABELS[row.category] || row.category}
                        </span>
                      </td>
                      <td className="num">{row.checkedInCount}</td>
                      <td className="num">{row.cancelledCount}</td>
                      <td className="num strong">{money(row.revenue)}</td>
                    </tr>
                  ))}
                </tbody>
                <tfoot>
                  <tr>
                    <th>Tổng cộng</th>
                    <th className="num">{reportTotals.checkedInCount}</th>
                    <th className="num">{reportTotals.cancelledCount}</th>
                    <th className="num highlight-money">{money(reportTotals.revenue)}</th>
                  </tr>
                </tfoot>
              </table>
            </div>
          </div>
        ) : (
          <div className="empty-report">
            Chọn tháng và bấm <strong>Xem báo cáo</strong> để tra cứu số liệu doanh thu.
          </div>
        )}
      </section>

      {/* Modal: Đặt buổi tập mới */}
      {activeModal?.type === "create" && (
        <div
          className="modal-backdrop"
          role="dialog"
          aria-modal="true"
          aria-labelledby="create-modal-title"
          onClick={(e) => {
            if (e.target === e.currentTarget) closeModal();
          }}
        >
          <div className="modal-dialog">
            <div className="modal-header">
              <div>
                <h2 id="create-modal-title">Đặt buổi tập mới</h2>
                <p className="card-desc">
                  Chọn huấn luyện viên và khung giờ hợp lệ (bắt đầu phút 00 hoặc 30, kết thúc trước 22:00)
                </p>
              </div>
              <button
                type="button"
                className="modal-close-btn"
                aria-label="Đóng cửa sổ đặt buổi"
                onClick={closeModal}
              >
                ×
              </button>
            </div>

            <form className="booking-form" onSubmit={handleCreate}>
              <div className="field field-span-2">
                <label htmlFor="trainer-select">Huấn luyện viên</label>
                <select
                  id="trainer-select"
                  value={form.trainerId}
                  onChange={(e) => setForm({ ...form, trainerId: e.target.value })}
                >
                  {trainers.map((trainer) => (
                    <option key={trainer.id} value={trainer.id}>
                      {trainer.name} — {CATEGORY_LABELS[trainer.category] || trainer.category} (
                      {money(trainer.sessionPrice)} · {trainer.sessionMinutes} phút)
                    </option>
                  ))}
                </select>
              </div>

              <div className="field field-span-2">
                <label htmlFor="member-input">Tên học viên</label>
                <input
                  id="member-input"
                  autoFocus
                  placeholder="Nhập họ tên học viên (VD: Nguyễn Minh Anh)"
                  value={form.memberName}
                  onChange={(e) => setForm({ ...form, memberName: e.target.value })}
                />
              </div>

              <div className="field">
                <label htmlFor="date-input">Ngày tập</label>
                <input
                  id="date-input"
                  type="date"
                  value={form.sessionDate}
                  onChange={(e) => setForm({ ...form, sessionDate: e.target.value })}
                />
              </div>

              <div className="field">
                <label htmlFor="time-input">Giờ bắt đầu</label>
                <input
                  id="time-input"
                  type="time"
                  step="1800"
                  value={form.startTime}
                  onChange={(e) => setForm({ ...form, startTime: e.target.value })}
                />
              </div>

              {selectedTrainer && (
                <div className="trainer-preview-box field-span-2">
                  <span className={`cat-badge cat-${selectedTrainer.category?.toLowerCase()}`}>
                    {CATEGORY_LABELS[selectedTrainer.category] || selectedTrainer.category}
                  </span>
                  <span>
                    Thời lượng: <strong>{selectedTrainer.sessionMinutes} phút</strong>
                    {previewEndTime ? ` (${form.startTime} – ${previewEndTime})` : ""}
                  </span>
                  <span>
                    Giá buổi: <strong>{money(selectedTrainer.sessionPrice)}</strong>
                  </span>
                </div>
              )}

              <div className="modal-footer field-span-2">
                <button type="button" className="btn btn-outline" onClick={closeModal}>
                  Hủy bỏ
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={busyKey === "create"}
                >
                  {busyKey === "create" ? "Đang đặt..." : "Xác nhận đặt buổi"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal: Đổi lịch buổi tập */}
      {activeModal?.type === "reschedule" && modalBooking && (
        <div
          className="modal-backdrop"
          role="dialog"
          aria-modal="true"
          aria-labelledby="reschedule-modal-title"
          onClick={(e) => {
            if (e.target === e.currentTarget) closeModal();
          }}
        >
          <div className="modal-dialog">
            <div className="modal-header">
              <div>
                <h2 id="reschedule-modal-title">Đổi lịch buổi #{modalBooking.id}</h2>
                <p className="card-desc">
                  Học viên: <strong>{modalBooking.memberName}</strong> · HLV:{" "}
                  <strong>{modalBooking.trainer?.name}</strong>
                </p>
              </div>
              <button
                type="button"
                className="modal-close-btn"
                aria-label="Đóng cửa sổ đổi lịch"
                onClick={closeModal}
              >
                ×
              </button>
            </div>

            <div className="modal-summary-grid">
              <div>
                <span className="summary-label">Lịch hiện tại</span>
                <strong>
                  {modalBooking.sessionDate} ({modalBooking.startTime} – {modalBooking.endTime})
                </strong>
              </div>
              <div>
                <span className="summary-label">Số lần đã đổi</span>
                <strong>{modalBooking.rescheduleCount} / 2 lần</strong>
              </div>
              <div>
                <span className="summary-label">Giá buổi tập</span>
                <strong>{money(modalBooking.price)}</strong>
              </div>
              <div>
                <span className="summary-label">Trạng thái</span>
                <strong>{STATUS_LABELS[modalBooking.status] || modalBooking.status}</strong>
              </div>
            </div>

            <form className="booking-form" onSubmit={handleReschedule}>
              <div className="field">
                <label htmlFor="reschedule-date">Ngày tập mới</label>
                <input
                  id="reschedule-date"
                  type="date"
                  value={activeRescheduleInput.newDate}
                  onChange={(e) =>
                    changeRescheduleInput(modalBooking.id, "newDate", e.target.value)
                  }
                />
              </div>

              <div className="field">
                <label htmlFor="reschedule-time">Giờ bắt đầu mới</label>
                <input
                  id="reschedule-time"
                  type="time"
                  step="1800"
                  value={activeRescheduleInput.newStartTime}
                  onChange={(e) =>
                    changeRescheduleInput(modalBooking.id, "newStartTime", e.target.value)
                  }
                />
              </div>

              <div className="policy-box field-span-2">
                <div className="policy-row">
                  <span>
                    Phí đổi lịch tính theo <strong>giờ bắt đầu mới</strong>: trước 12:00 (10%) ·
                    12:00–16:30 (20%) · từ 17:00 (30%), làm tròn đến nghìn đồng. Ngày mới tối đa +7
                    ngày so với ngày tập hiện tại.
                  </span>
                  {activeRatePreview && (
                    <span className="rate-chip">Mức phí khung giờ: {activeRatePreview}%</span>
                  )}
                </div>
              </div>

              <div className="modal-footer field-span-2">
                <button type="button" className="btn btn-outline" onClick={closeModal}>
                  Hủy bỏ
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={busyKey === `reschedule-${modalBooking.id}`}
                >
                  {busyKey === `reschedule-${modalBooking.id}`
                    ? "Đang lưu..."
                    : "Xác nhận đổi lịch"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal: Hủy buổi tập */}
      {activeModal?.type === "cancel" && modalBooking && (
        <div
          className="modal-backdrop"
          role="dialog"
          aria-modal="true"
          aria-labelledby="cancel-modal-title"
          onClick={(e) => {
            if (e.target === e.currentTarget) closeModal();
          }}
        >
          <div className="modal-dialog">
            <div className="modal-header">
              <div>
                <h2 id="cancel-modal-title">Hủy buổi tập #{modalBooking.id}</h2>
                <p className="card-desc">
                  Học viên: <strong>{modalBooking.memberName}</strong> · HLV:{" "}
                  <strong>{modalBooking.trainer?.name}</strong>
                </p>
              </div>
              <button
                type="button"
                className="modal-close-btn"
                aria-label="Đóng cửa sổ hủy buổi"
                onClick={closeModal}
              >
                ×
              </button>
            </div>

            <div className="modal-summary-grid">
              <div>
                <span className="summary-label">Lịch buổi tập</span>
                <strong>
                  {modalBooking.sessionDate} ({modalBooking.startTime} – {modalBooking.endTime})
                </strong>
              </div>
              <div>
                <span className="summary-label">Trạng thái</span>
                <strong>{STATUS_LABELS[modalBooking.status] || modalBooking.status}</strong>
              </div>
              <div>
                <span className="summary-label">Giá buổi tập</span>
                <strong>{money(modalBooking.price)}</strong>
              </div>
              <div>
                <span className="summary-label">Phí đổi lịch đã trả</span>
                <strong>{money(modalBooking.rescheduleFee)}</strong>
              </div>
            </div>

            <form className="booking-form" onSubmit={handleCancel}>
              <div className="field field-span-2">
                <label htmlFor="cancel-by-select">Bên yêu cầu hủy</label>
                <select
                  id="cancel-by-select"
                  value={cancelByInputs[modalBooking.id] || "MEMBER"}
                  onChange={(e) =>
                    setCancelByInputs((prev) => ({
                      ...prev,
                      [modalBooking.id]: e.target.value,
                    }))
                  }
                >
                  <option value="MEMBER">Học viên hủy (MEMBER)</option>
                  <option value="GYM">Phòng tập hủy (GYM)</option>
                </select>
              </div>

              <div className="policy-box policy-danger field-span-2">
                <p>
                  <strong>Học viên hủy:</strong> báo trước ≥ 3 ngày phạt 0%, 1–2 ngày phạt 30%,
                  đúng ngày hoặc quá ngày (vắng mặt) phạt 50% giá buổi (không hoàn phí đổi lịch).
                </p>
                <p>
                  <strong>Phòng tập hủy:</strong> phạt 0%, hoàn 100% giá buổi + toàn bộ phí đổi
                  lịch đã trả.
                </p>
              </div>

              <div className="modal-footer field-span-2">
                <button type="button" className="btn btn-outline" onClick={closeModal}>
                  Đóng
                </button>
                <button
                  type="submit"
                  className="btn btn-danger"
                  disabled={busyKey === `cancel-${modalBooking.id}`}
                >
                  {busyKey === `cancel-${modalBooking.id}`
                    ? "Đang xử lý..."
                    : "Xác nhận hủy buổi"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal: Lịch sử đổi lịch */}
      {activeModal?.type === "history" && modalBooking && (
        <div
          className="modal-backdrop"
          role="dialog"
          aria-modal="true"
          aria-labelledby="history-modal-title"
          onClick={(e) => {
            if (e.target === e.currentTarget) closeModal();
          }}
        >
          <div className="modal-dialog modal-wide">
            <div className="modal-header">
              <div>
                <h2 id="history-modal-title">
                  Lịch sử đổi lịch — Buổi #{modalBooking.id}
                </h2>
                <p className="card-desc">
                  Học viên: <strong>{modalBooking.memberName}</strong> · HLV:{" "}
                  <strong>{modalBooking.trainer?.name}</strong> · Tổng phí đổi lịch:{" "}
                  <strong>{money(modalBooking.rescheduleFee)}</strong>
                </p>
              </div>
              <button
                type="button"
                className="modal-close-btn"
                aria-label="Đóng cửa sổ lịch sử"
                onClick={closeModal}
              >
                ×
              </button>
            </div>

            {historyData.loading && historyData.bookingId === modalBooking.id ? (
              <div className="history-empty">Đang tải lịch sử từ MySQL...</div>
            ) : historyData.history.length === 0 ? (
              <div className="history-empty-box">
                {modalBooking.rescheduleCount > 0
                  ? `Chưa có bản ghi chi tiết mới (dữ liệu buổi tập ghi nhận đã đổi ${modalBooking.rescheduleCount} lần, tổng phí ${money(modalBooking.rescheduleFee)}).`
                  : "Chưa có lần đổi lịch nào cho buổi tập này."}
              </div>
            ) : (
              <ul className="history-timeline">
                {historyData.history.map((entry, index) => (
                  <li key={entry.id || index} className="history-item">
                    <span className="history-step">Lần {index + 1}</span>
                    <span className="history-route">
                      <strong>
                        {entry.oldDate} {entry.oldStartTime}
                      </strong>
                      <span className="arrow">→</span>
                      <strong className="new-slot">
                        {entry.newDate} {entry.newStartTime}
                      </strong>
                    </span>
                    <span className="history-fee">Phí: {money(entry.fee)}</span>
                    <span className="history-date">Ngày thực hiện: {entry.createdAt}</span>
                  </li>
                ))}
              </ul>
            )}

            <div className="modal-footer">
              <button type="button" className="btn btn-primary" onClick={closeModal}>
                Đóng
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
