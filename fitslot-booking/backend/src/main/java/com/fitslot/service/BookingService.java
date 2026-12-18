package com.fitslot.service;

import com.fitslot.dto.CreateBookingRequest;
import com.fitslot.exception.ApiException;
import com.fitslot.model.Booking;
import com.fitslot.model.BookingStatus;
import com.fitslot.model.CancelledBy;
import com.fitslot.model.ClassCategory;
import com.fitslot.model.RescheduleLog;
import com.fitslot.model.Trainer;
import com.fitslot.repository.BookingRepository;
import com.fitslot.repository.RescheduleLogRepository;
import com.fitslot.repository.TrainerRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {
  public static final LocalTime OPENING_TIME = LocalTime.of(6, 0);
  public static final LocalTime CLOSING_TIME = LocalTime.of(22, 0);
  private static final List<BookingStatus> ACTIVE_STATUSES = List.of(BookingStatus.BOOKED, BookingStatus.CHECKED_IN);
  private static final int MAX_RESCHEDULES = 2;
  private static final int MAX_RESCHEDULE_DAYS_AHEAD = 7;

  private final BookingRepository bookingRepository;
  private final TrainerRepository trainerRepository;
  private final RescheduleLogRepository rescheduleLogRepository;
  private final String configuredToday;

  public BookingService(
      BookingRepository bookingRepository,
      TrainerRepository trainerRepository,
      RescheduleLogRepository rescheduleLogRepository,
      @Value("${fitslot.today:2026-12-22}") String configuredToday) {
    this.bookingRepository = bookingRepository;
    this.trainerRepository = trainerRepository;
    this.rescheduleLogRepository = rescheduleLogRepository;
    this.configuredToday = configuredToday;
  }

  public LocalDate getToday() {
    return LocalDate.parse(configuredToday);
  }

  public LocalDate parseStrictDate(String rawDate, String fieldName) {
    if (rawDate == null || !rawDate.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
      throw new ApiException(HttpStatus.BAD_REQUEST, fieldName + " must be a valid YYYY-MM-DD date");
    }
    try {
      return LocalDate.parse(rawDate);
    } catch (DateTimeParseException ex) {
      throw new ApiException(HttpStatus.BAD_REQUEST, fieldName + " is not a valid calendar date");
    }
  }

  /** HH:mm, minutes 00 or 30, the session starts at 06:00 or later and ends at 22:00 or earlier. */
  public LocalTime parseStartTime(String rawTime, String fieldName, int sessionMinutes) {
    if (rawTime == null || !rawTime.matches("^\\d{2}:\\d{2}$")) {
      throw new ApiException(HttpStatus.BAD_REQUEST, fieldName + " must be a valid HH:mm time");
    }
    LocalTime time;
    try {
      time = LocalTime.parse(rawTime);
    } catch (DateTimeParseException ex) {
      throw new ApiException(HttpStatus.BAD_REQUEST, fieldName + " is not a valid time");
    }
    if (time.getMinute() != 0 && time.getMinute() != 30) {
      throw new ApiException(HttpStatus.BAD_REQUEST, fieldName + " must start on the hour or half hour");
    }
    if (time.isBefore(OPENING_TIME) || time.isAfter(CLOSING_TIME.minusMinutes(sessionMinutes))) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "The session must start at 06:00 or later and end by 22:00");
    }
    return time;
  }

  /** Each session runs from its start (included) to its end (excluded): 08:00-09:00 and 09:00-10:00 do not overlap. */
  public static boolean timesOverlap(LocalTime startA, LocalTime endA, LocalTime startB, LocalTime endB) {
    return startA.isBefore(endB) && startB.isBefore(endA);
  }

  public List<Trainer> listTrainers() {
    return trainerRepository.findAllByOrderByIdAsc();
  }

  /** Sessions are listed by session date, then start time (earliest first), then id. */
  public List<Booking> listBookings(String statusFilter, String categoryFilter) {
    BookingStatus status = null;
    if (statusFilter != null && !statusFilter.isEmpty()) {
      try {
        status = BookingStatus.valueOf(statusFilter);
      } catch (IllegalArgumentException ex) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid status filter");
      }
    }
    ClassCategory category = null;
    if (categoryFilter != null && !categoryFilter.isEmpty()) {
      try {
        category = ClassCategory.valueOf(categoryFilter);
      } catch (IllegalArgumentException ex) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid category filter");
      }
    }

    List<Booking> bookings = bookingRepository.findAllByOrderBySessionDateAscStartTimeAscIdAsc();
    if (status != null) {
      final BookingStatus targetStatus = status;
      bookings = bookings.stream().filter(b -> b.getStatus() == targetStatus).toList();
    }
    if (category != null) {
      final ClassCategory targetCategory = category;
      bookings = bookings.stream().filter(b -> b.getTrainer().getCategory() == targetCategory).toList();
    }
    return bookings;
  }

  private Booking findBooking(Long bookingId) {
    return bookingRepository.findById(bookingId)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found"));
  }

  /** Check-in chuyển buổi BOOKED sang CHECKED_IN, chỉ đúng ngày tập (sessionDate = today). */
  public Booking checkInBooking(Long bookingId) {
    Booking booking = findBooking(bookingId);
    if (booking.getStatus() != BookingStatus.BOOKED) {
      throw new ApiException(HttpStatus.CONFLICT, "Only BOOKED sessions can be checked in");
    }
    if (!booking.getSessionDate().equals(getToday())) {
      throw new ApiException(HttpStatus.CONFLICT, "Check-in is only allowed on the session date");
    }
    booking.setStatus(BookingStatus.CHECKED_IN);
    return bookingRepository.save(booking);
  }

  /** Làm tròn đến nghìn đồng: lẻ từ 500 trở lên lên nghìn, dưới 500 bỏ. */
  public static int roundToThousand(int amount) {
    return (amount + 500) / 1000 * 1000;
  }

  /** Phí đổi lịch theo giờ bắt đầu mới: trước 12:00 10%, 12:00-17:00 20%, từ 17:00 30%. */
  public int reschedulePercent(String newStartTime) {
    return reschedulePercent(LocalTime.parse(newStartTime));
  }

  private int reschedulePercent(LocalTime newStartTime) {
    if (newStartTime.isBefore(LocalTime.NOON)) {
      return 10;
    }
    if (newStartTime.isBefore(LocalTime.of(17, 0))) {
      return 20;
    }
    return 30;
  }

  @Transactional
  public Map<String, Object> rescheduleBooking(Long bookingId, String newDate, String newStartTime) {
    Booking booking = findBooking(bookingId);
    if (booking.getStatus() != BookingStatus.BOOKED) {
      throw new ApiException(HttpStatus.CONFLICT, "Only BOOKED sessions can be rescheduled");
    }
    if (!booking.getSessionDate().isAfter(getToday())) {
      throw new ApiException(HttpStatus.CONFLICT, "Sessions today or in the past cannot be rescheduled");
    }
    LocalDate parsedNewDate = parseStrictDate(newDate, "newDate");
    if (!parsedNewDate.isAfter(getToday())) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "newDate must be after today");
    }
    if (parsedNewDate.isAfter(booking.getSessionDate().plusDays(MAX_RESCHEDULE_DAYS_AHEAD))) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "newDate must be within 7 days of the current session date");
    }
    Trainer trainer = booking.getTrainer();
    LocalTime parsedNewStartTime = parseStartTime(newStartTime, "newStartTime", trainer.getSessionMinutes());
    if (parsedNewDate.equals(booking.getSessionDate()) && parsedNewStartTime.equals(booking.getStartTime())) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "The new date and start time must differ from the current session");
    }
    if (booking.getRescheduleCount() >= MAX_RESCHEDULES) {
      throw new ApiException(HttpStatus.CONFLICT, "A session can be rescheduled at most twice");
    }
    LocalTime newEndTime = parsedNewStartTime.plusMinutes(trainer.getSessionMinutes());
    boolean overlaps = bookingRepository
        .findByTrainerIdAndSessionDateAndStatusIn(trainer.getId(), parsedNewDate, ACTIVE_STATUSES)
        .stream()
        .filter(other -> !Objects.equals(other.getId(), booking.getId()))
        .anyMatch(other -> timesOverlap(
            parsedNewStartTime, newEndTime, other.getStartTime(), other.getStartTime().plusMinutes(trainer.getSessionMinutes())));
    if (overlaps) {
      throw new ApiException(HttpStatus.CONFLICT, "The trainer already has a session at this time");
    }

    LocalDate oldDate = booking.getSessionDate();
    LocalTime oldStartTime = booking.getStartTime();
    int fee = roundToThousand(booking.getPrice() * reschedulePercent(parsedNewStartTime) / 100);
    booking.setSessionDate(parsedNewDate);
    booking.setStartTime(parsedNewStartTime);
    booking.setRescheduleCount(booking.getRescheduleCount() + 1);
    booking.setRescheduleFee(booking.getRescheduleFee() + fee);
    Booking saved = bookingRepository.save(booking);

    RescheduleLog log = new RescheduleLog();
    log.setBookingId(booking.getId());
    log.setOldDate(oldDate);
    log.setOldStartTime(oldStartTime);
    log.setNewDate(parsedNewDate);
    log.setNewStartTime(parsedNewStartTime);
    log.setFee(fee);
    log.setCreatedAt(getToday());
    rescheduleLogRepository.save(log);

    List<RescheduleLog> history = rescheduleLogRepository.findByBookingIdOrderByIdAsc(booking.getId());
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("booking", saved);
    result.put("fee", fee);
    result.put("history", history);
    return result;
  }

  public Map<String, Object> getBookingDetail(Long bookingId) {
    Booking booking = findBooking(bookingId);
    List<RescheduleLog> history = rescheduleLogRepository.findByBookingIdOrderByIdAsc(bookingId);
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("booking", booking);
    result.put("history", history);
    return result;
  }

  /**
   * Hủy buổi BOOKED. MEMBER: báo trước >=3 ngày phạt 0%, 1-2 ngày 30%, <=0 ngày 50% (gồm đúng ngày
   * và buổi đã qua ngày - vắng mặt, Phương án A). GYM: không phạt, hoàn giá + phí đổi lịch.
   */
  @Transactional
  public Booking cancelBooking(Long bookingId, String cancelledBy) {
    Booking booking = findBooking(bookingId);
    if (booking.getStatus() != BookingStatus.BOOKED) {
      throw new ApiException(HttpStatus.CONFLICT, "Only BOOKED sessions can be cancelled");
    }
    if (cancelledBy == null || cancelledBy.isBlank()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "cancelledBy is required");
    }
    CancelledBy actor;
    try {
      actor = CancelledBy.valueOf(cancelledBy);
    } catch (IllegalArgumentException ex) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "cancelledBy must be MEMBER or GYM");
    }

    long daysAdvance = ChronoUnit.DAYS.between(getToday(), booking.getSessionDate());
    int cancelFee;
    int refundAmount;
    if (actor == CancelledBy.GYM) {
      cancelFee = 0;
      refundAmount = booking.getPrice() + booking.getRescheduleFee();
    } else {
      int percent;
      if (daysAdvance >= 3) {
        percent = 0;
      } else if (daysAdvance >= 1) {
        percent = 30;
      } else {
        percent = 50;
      }
      cancelFee = roundToThousand(booking.getPrice() * percent / 100);
      refundAmount = booking.getPrice() - cancelFee;
    }

    booking.setCancelFee(cancelFee);
    booking.setRefundAmount(refundAmount);
    booking.setCancelledBy(actor);
    booking.setStatus(BookingStatus.CANCELLED);
    booking.setCancelledDate(getToday());
    return bookingRepository.save(booking);
  }

  public List<Map<String, Object>> monthlyReport(String month) {
    if (month == null || !month.matches("^\\d{4}-\\d{2}$")) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "month must be in YYYY-MM format");
    }
    YearMonth yearMonth;
    try {
      yearMonth = YearMonth.parse(month);
    } catch (DateTimeParseException ex) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "month is not a valid calendar month");
    }
    List<Booking> bookings = bookingRepository.findBySessionDateBetween(
        yearMonth.atDay(1), yearMonth.atEndOfMonth());

    List<Map<String, Object>> rows = new ArrayList<>();
    for (ClassCategory category : List.of(ClassCategory.YOGA, ClassCategory.BOXING, ClassCategory.FITNESS)) {
      int checkedInCount = 0;
      int cancelledCount = 0;
      int revenue = 0;
      for (Booking booking : bookings) {
        if (booking.getTrainer().getCategory() != category) {
          continue;
        }
        if (booking.getStatus() == BookingStatus.CHECKED_IN) {
          checkedInCount++;
          revenue += booking.getPrice() + booking.getRescheduleFee() - booking.getRefundAmount();
        } else if (booking.getStatus() == BookingStatus.CANCELLED) {
          cancelledCount++;
          revenue += booking.getPrice() + booking.getRescheduleFee() - booking.getRefundAmount();
        }
      }
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("category", category.name());
      row.put("checkedInCount", checkedInCount);
      row.put("cancelledCount", cancelledCount);
      row.put("revenue", revenue);
      rows.add(row);
    }
    return rows;
  }

  private boolean trainerIsBusy(Trainer trainer, LocalDate date, LocalTime start) {
    LocalTime end = start.plusMinutes(trainer.getSessionMinutes());
    return bookingRepository.findByTrainerIdAndSessionDateAndStatusIn(trainer.getId(), date, ACTIVE_STATUSES).stream()
        .anyMatch(other -> timesOverlap(start, end, other.getStartTime(), other.getEndTime()));
  }

  public Booking createBooking(CreateBookingRequest request) {
    if (request == null || request.getMemberName() == null || request.getMemberName().isBlank()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "memberName is required");
    }
    if (request.getTrainerId() == null) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "trainerId is required");
    }
    Trainer trainer = trainerRepository.findById(request.getTrainerId())
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Trainer not found"));
    LocalDate sessionDate = parseStrictDate(request.getSessionDate(), "sessionDate");
    if (sessionDate.isBefore(getToday())) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "sessionDate cannot be in the past");
    }
    LocalTime startTime = parseStartTime(request.getStartTime(), "startTime", trainer.getSessionMinutes());
    if (trainerIsBusy(trainer, sessionDate, startTime)) {
      throw new ApiException(HttpStatus.CONFLICT, "The trainer already has a session at this time");
    }

    Booking booking = new Booking();
    booking.setTrainer(trainer);
    booking.setMemberName(request.getMemberName().trim());
    booking.setSessionDate(sessionDate);
    booking.setStartTime(startTime);
    booking.setPrice(trainer.getSessionPrice());
    booking.setStatus(BookingStatus.BOOKED);
    return bookingRepository.save(booking);
  }
}
