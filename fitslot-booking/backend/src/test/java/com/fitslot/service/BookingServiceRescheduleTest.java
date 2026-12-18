package com.fitslot.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fitslot.exception.ApiException;
import com.fitslot.model.Booking;
import com.fitslot.model.BookingStatus;
import com.fitslot.model.ClassCategory;
import com.fitslot.model.RescheduleLog;
import com.fitslot.model.Trainer;
import com.fitslot.repository.BookingRepository;
import com.fitslot.repository.RescheduleLogRepository;
import com.fitslot.repository.TrainerRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;

/** Kiểm tra đổi lịch có phí, kiểm tra trùng giờ và lưu lịch sử. Hôm nay của hệ thống: 2026-12-22. */
class BookingServiceRescheduleTest {
  private static final LocalDate TODAY = LocalDate.of(2026, 12, 22);
  private static final List<BookingStatus> ACTIVE_STATUSES =
      List.of(BookingStatus.BOOKED, BookingStatus.CHECKED_IN);

  private BookingRepository bookingRepository;
  private TrainerRepository trainerRepository;
  private RescheduleLogRepository rescheduleLogRepository;
  private BookingService service;

  @BeforeEach
  void setUp() {
    bookingRepository = mock(BookingRepository.class);
    trainerRepository = mock(TrainerRepository.class);
    rescheduleLogRepository = mock(RescheduleLogRepository.class);
    service = new BookingService(bookingRepository, trainerRepository, rescheduleLogRepository, "2026-12-22");
  }

  private Trainer trainer(long id, ClassCategory category, int sessionMinutes) {
    Trainer trainer = new Trainer();
    trainer.setId(id);
    trainer.setName("Trainer " + id);
    trainer.setCategory(category);
    trainer.setSessionPrice(185000);
    trainer.setSessionMinutes(sessionMinutes);
    return trainer;
  }

  private Booking booking(
      long id, Trainer trainer, BookingStatus status, LocalDate date, LocalTime start, int price) {
    Booking booking = new Booking();
    booking.setId(id);
    booking.setTrainer(trainer);
    booking.setMemberName("Member " + id);
    booking.setStatus(status);
    booking.setSessionDate(date);
    booking.setStartTime(start);
    booking.setPrice(price);
    return booking;
  }

  private void stubFound(Booking booking) {
    when(bookingRepository.findById(booking.getId())).thenReturn(Optional.of(booking));
    when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));
  }

  private void stubNoConflict(Trainer trainer, LocalDate date) {
    when(bookingRepository.findByTrainerIdAndSessionDateAndStatusIn(trainer.getId(), date, ACTIVE_STATUSES))
        .thenReturn(List.of());
  }

  private static void assertStatus(Runnable action, HttpStatus status) {
    assertThatThrownBy(action::run)
        .isInstanceOfSatisfying(ApiException.class, ex -> assertThat(ex.getStatus()).isEqualTo(status));
  }

  private Map<String, Object> rescheduleWithPrice(int price, String newStartTime) {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(8, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 25), LocalTime.of(19, 0), price);
    stubFound(booking);
    LocalDate newDate = LocalDate.of(2026, 12, 26);
    stubNoConflict(trainer, newDate);
    when(rescheduleLogRepository.findByBookingIdOrderByIdAsc(8L)).thenReturn(List.of());
    return service.rescheduleBooking(8L, "2026-12-26", newStartTime);
  }

  @Test
  void reschedulePercent_beforeNoon_is10Percent() {
    assertThat(service.reschedulePercent("07:00")).isEqualTo(10);
    assertThat(service.reschedulePercent("11:30")).isEqualTo(10);
  }

  @Test
  void reschedulePercent_atNoon_is20Percent() {
    assertThat(service.reschedulePercent("12:00")).isEqualTo(20);
  }

  @Test
  void reschedulePercent_before17_is20Percent() {
    assertThat(service.reschedulePercent("16:30")).isEqualTo(20);
  }

  @Test
  void reschedulePercent_at17_is30Percent() {
    assertThat(service.reschedulePercent("17:00")).isEqualTo(30);
    assertThat(service.reschedulePercent("21:00")).isEqualTo(30);
  }

  @Test
  void roundToThousand_roundsHalfUpToNearestThousand() {
    assertThat(BookingService.roundToThousand(18500)).isEqualTo(19000);
    assertThat(BookingService.roundToThousand(18499)).isEqualTo(18000);
    assertThat(BookingService.roundToThousand(37000)).isEqualTo(37000);
  }

  @Test
  void reschedule_feeAtMorning_is10PercentRounded() {
    Map<String, Object> result = rescheduleWithPrice(185000, "07:00");
    assertThat(result.get("fee")).isEqualTo(19000);
  }

  @Test
  void reschedule_feeAtNoon_is20Percent() {
    assertThat(rescheduleWithPrice(150000, "12:00").get("fee")).isEqualTo(30000);
  }

  @Test
  void reschedule_feeAt17_is30Percent() {
    assertThat(rescheduleWithPrice(150000, "17:00").get("fee")).isEqualTo(45000);
  }

  @Test
  void reschedule_overlapsAnotherActiveSession_throws409() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(8, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 25), LocalTime.of(19, 0), 185000);
    Booking other = booking(99, trainer, BookingStatus.CHECKED_IN, LocalDate.of(2026, 12, 26), LocalTime.of(9, 0), 185000);
    stubFound(booking);
    LocalDate newDate = LocalDate.of(2026, 12, 26);
    when(bookingRepository.findByTrainerIdAndSessionDateAndStatusIn(trainer.getId(), newDate, ACTIVE_STATUSES))
        .thenReturn(List.of(other));

    assertStatus(() -> service.rescheduleBooking(8L, "2026-12-26", "09:30"), HttpStatus.CONFLICT);
  }

  @Test
  void reschedule_startingWhenAnotherSessionEnds_succeeds() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(8, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 25), LocalTime.of(19, 0), 185000);
    Booking other = booking(99, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 26), LocalTime.of(9, 0), 185000);
    stubFound(booking);
    LocalDate newDate = LocalDate.of(2026, 12, 26);
    when(bookingRepository.findByTrainerIdAndSessionDateAndStatusIn(trainer.getId(), newDate, ACTIVE_STATUSES))
        .thenReturn(List.of(other));
    when(rescheduleLogRepository.findByBookingIdOrderByIdAsc(8L)).thenReturn(List.of());

    Map<String, Object> result = service.rescheduleBooking(8L, "2026-12-26", "10:00");

    Booking updated = (Booking) result.get("booking");
    assertThat(updated.getSessionDate()).isEqualTo(newDate);
    assertThat(updated.getStartTime()).isEqualTo(LocalTime.of(10, 0));
  }

  @Test
  void reschedule_ignoresCancelledSessionsAtSameTime() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(8, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 25), LocalTime.of(19, 0), 185000);
    stubFound(booking);
    LocalDate newDate = LocalDate.of(2026, 12, 26);
    stubNoConflict(trainer, newDate);
    when(rescheduleLogRepository.findByBookingIdOrderByIdAsc(8L)).thenReturn(List.of());

    Map<String, Object> result = service.rescheduleBooking(8L, "2026-12-26", "09:00");

    assertThat(result.get("booking")).isSameAs(booking);
    verify(bookingRepository).findByTrainerIdAndSessionDateAndStatusIn(trainer.getId(), newDate, ACTIVE_STATUSES);
  }

  @Test
  void reschedule_excludesItselfFromOverlapCheck() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(8, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 25), LocalTime.of(19, 0), 185000);
    stubFound(booking);
    LocalDate newDate = LocalDate.of(2026, 12, 25);
    when(bookingRepository.findByTrainerIdAndSessionDateAndStatusIn(trainer.getId(), newDate, ACTIVE_STATUSES))
        .thenReturn(List.of(booking));
    when(rescheduleLogRepository.findByBookingIdOrderByIdAsc(8L)).thenReturn(List.of());

    Map<String, Object> result = service.rescheduleBooking(8L, "2026-12-25", "19:30");

    assertThat(((Booking) result.get("booking")).getStartTime()).isEqualTo(LocalTime.of(19, 30));
  }

  @Test
  void reschedule_thirdTime_throws409() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(9, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 27), LocalTime.of(8, 0), 150000);
    booking.setRescheduleCount(2);
    booking.setRescheduleFee(45000);
    when(bookingRepository.findById(9L)).thenReturn(Optional.of(booking));

    assertStatus(() -> service.rescheduleBooking(9L, "2026-12-28", "07:00"), HttpStatus.CONFLICT);
  }

  @Test
  void reschedule_todaySession_throws409() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(1, trainer, BookingStatus.BOOKED, TODAY, LocalTime.of(7, 0), 185000);
    when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

    assertStatus(() -> service.rescheduleBooking(1L, "2026-12-23", "07:00"), HttpStatus.CONFLICT);
  }

  @Test
  void reschedule_pastSession_throws409() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(1, trainer, BookingStatus.BOOKED, TODAY.minusDays(1), LocalTime.of(7, 0), 185000);
    when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

    assertStatus(() -> service.rescheduleBooking(1L, "2026-12-23", "07:00"), HttpStatus.CONFLICT);
  }

  @Test
  void reschedule_checkedInSession_throws409() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(1, trainer, BookingStatus.CHECKED_IN, LocalDate.of(2026, 12, 25), LocalTime.of(7, 0), 185000);
    when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

    assertStatus(() -> service.rescheduleBooking(1L, "2026-12-26", "07:00"), HttpStatus.CONFLICT);
  }

  @Test
  void reschedule_cancelledSession_throws409() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(1, trainer, BookingStatus.CANCELLED, LocalDate.of(2026, 12, 25), LocalTime.of(7, 0), 185000);
    when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

    assertStatus(() -> service.rescheduleBooking(1L, "2026-12-26", "07:00"), HttpStatus.CONFLICT);
  }

  @Test
  void reschedule_notFound_throws404() {
    when(bookingRepository.findById(9999L)).thenReturn(Optional.empty());

    assertStatus(() -> service.rescheduleBooking(9999L, "2026-12-26", "07:00"), HttpStatus.NOT_FOUND);
  }

  @Test
  void reschedule_moreThanSevenDaysAfterCurrentSession_throws400() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(8, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 25), LocalTime.of(19, 0), 185000);
    when(bookingRepository.findById(8L)).thenReturn(Optional.of(booking));

    assertStatus(() -> service.rescheduleBooking(8L, "2027-01-02", "07:00"), HttpStatus.BAD_REQUEST);
  }

  @Test
  void reschedule_exactlySevenDaysAfterCurrentSession_succeeds() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(8, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 25), LocalTime.of(19, 0), 185000);
    stubFound(booking);
    LocalDate newDate = LocalDate.of(2027, 1, 1);
    stubNoConflict(trainer, newDate);
    when(rescheduleLogRepository.findByBookingIdOrderByIdAsc(8L)).thenReturn(List.of());

    Map<String, Object> result = service.rescheduleBooking(8L, "2027-01-01", "07:00");

    assertThat(((Booking) result.get("booking")).getSessionDate()).isEqualTo(newDate);
  }

  @Test
  void reschedule_badDateFormat_throws400() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(8, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 25), LocalTime.of(19, 0), 185000);
    when(bookingRepository.findById(8L)).thenReturn(Optional.of(booking));

    assertStatus(() -> service.rescheduleBooking(8L, "2026/12/27", "07:00"), HttpStatus.BAD_REQUEST);
    assertStatus(() -> service.rescheduleBooking(8L, "2026-02-30", "07:00"), HttpStatus.BAD_REQUEST);
  }

  @Test
  void reschedule_newDateNotAfterToday_throws400() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(8, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 25), LocalTime.of(19, 0), 185000);
    when(bookingRepository.findById(8L)).thenReturn(Optional.of(booking));

    assertStatus(() -> service.rescheduleBooking(8L, "2026-12-22", "07:00"), HttpStatus.BAD_REQUEST);
  }

  @Test
  void reschedule_minutesNotHalfHour_throws400() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(8, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 25), LocalTime.of(19, 0), 185000);
    when(bookingRepository.findById(8L)).thenReturn(Optional.of(booking));

    assertStatus(() -> service.rescheduleBooking(8L, "2026-12-26", "07:15"), HttpStatus.BAD_REQUEST);
  }

  @Test
  void reschedule_endTimeAfterClosing_throws400() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 90);
    Booking booking = booking(8, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 25), LocalTime.of(19, 0), 185000);
    when(bookingRepository.findById(8L)).thenReturn(Optional.of(booking));

    assertStatus(() -> service.rescheduleBooking(8L, "2026-12-26", "21:00"), HttpStatus.BAD_REQUEST);
  }

  @Test
  void reschedule_sameDateAndTime_throws400() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(8, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 25), LocalTime.of(19, 0), 185000);
    when(bookingRepository.findById(8L)).thenReturn(Optional.of(booking));

    assertStatus(() -> service.rescheduleBooking(8L, "2026-12-25", "19:00"), HttpStatus.BAD_REQUEST);
  }

  @Test
  void reschedule_success_updatesBookingSavesLogAndReturnsHistory() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(8, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 25), LocalTime.of(19, 0), 185000);
    booking.setRescheduleCount(1);
    booking.setRescheduleFee(45000);
    stubFound(booking);
    LocalDate newDate = LocalDate.of(2026, 12, 27);
    stubNoConflict(trainer, newDate);
    RescheduleLog previousLog = new RescheduleLog();
    previousLog.setId(1L);
    RescheduleLog savedLog = new RescheduleLog();
    savedLog.setId(2L);
    when(rescheduleLogRepository.save(any(RescheduleLog.class))).thenReturn(savedLog);
    when(rescheduleLogRepository.findByBookingIdOrderByIdAsc(8L)).thenReturn(List.of(previousLog, savedLog));

    Map<String, Object> result = service.rescheduleBooking(8L, "2026-12-27", "07:00");

    Booking updated = (Booking) result.get("booking");
    assertThat(updated.getSessionDate()).isEqualTo(newDate);
    assertThat(updated.getStartTime()).isEqualTo(LocalTime.of(7, 0));
    assertThat(updated.getRescheduleCount()).isEqualTo(2);
    assertThat(updated.getRescheduleFee()).isEqualTo(64000);
    assertThat(result.get("fee")).isEqualTo(19000);
    assertThat(result.get("history")).isEqualTo(List.of(previousLog, savedLog));
    verify(bookingRepository).save(booking);

    ArgumentCaptor<RescheduleLog> logCaptor = ArgumentCaptor.forClass(RescheduleLog.class);
    verify(rescheduleLogRepository).save(logCaptor.capture());
    RescheduleLog saved = logCaptor.getValue();
    assertThat(saved.getBookingId()).isEqualTo(8L);
    assertThat(saved.getOldDate()).isEqualTo(LocalDate.of(2026, 12, 25));
    assertThat(saved.getOldStartTime()).isEqualTo(LocalTime.of(19, 0));
    assertThat(saved.getNewDate()).isEqualTo(newDate);
    assertThat(saved.getNewStartTime()).isEqualTo(LocalTime.of(7, 0));
    assertThat(saved.getFee()).isEqualTo(19000);
    assertThat(saved.getCreatedAt()).isEqualTo(TODAY);
  }

  @Test
  void getBookingDetail_returnsBookingAndHistory() {
    Trainer trainer = trainer(1, ClassCategory.YOGA, 60);
    Booking booking = booking(8, trainer, BookingStatus.BOOKED, LocalDate.of(2026, 12, 25), LocalTime.of(19, 0), 185000);
    when(bookingRepository.findById(8L)).thenReturn(Optional.of(booking));
    RescheduleLog log = new RescheduleLog();
    log.setId(1L);
    when(rescheduleLogRepository.findByBookingIdOrderByIdAsc(8L)).thenReturn(List.of(log));

    Map<String, Object> result = service.getBookingDetail(8L);

    assertThat(result.get("booking")).isSameAs(booking);
    assertThat(result.get("history")).isEqualTo(List.of(log));
  }

  @Test
  void getBookingDetail_notFound_throws404() {
    when(bookingRepository.findById(9999L)).thenReturn(Optional.empty());

    assertStatus(() -> service.getBookingDetail(9999L), HttpStatus.NOT_FOUND);
  }
}
