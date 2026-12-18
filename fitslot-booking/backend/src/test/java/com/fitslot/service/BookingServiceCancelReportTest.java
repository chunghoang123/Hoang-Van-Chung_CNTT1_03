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
import com.fitslot.model.CancelledBy;
import com.fitslot.model.ClassCategory;
import com.fitslot.model.Trainer;
import com.fitslot.repository.BookingRepository;
import com.fitslot.repository.RescheduleLogRepository;
import com.fitslot.repository.TrainerRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

/** Kiểm tra hủy buổi, phí phạt theo số ngày báo trước và quy tắc vắng mặt. Hôm nay: 2026-12-22. */
class BookingServiceCancelReportTest {
  private static final LocalDate TODAY = LocalDate.of(2026, 12, 22);

  private BookingRepository bookingRepository;
  private BookingService service;

  @BeforeEach
  void setUp() {
    bookingRepository = mock(BookingRepository.class);
    service = new BookingService(
        bookingRepository,
        mock(TrainerRepository.class),
        mock(RescheduleLogRepository.class),
        "2026-12-22");
  }

  private Trainer trainer(long id) {
    Trainer trainer = new Trainer();
    trainer.setId(id);
    trainer.setName("Trainer " + id);
    trainer.setCategory(ClassCategory.YOGA);
    trainer.setSessionPrice(220000);
    trainer.setSessionMinutes(60);
    return trainer;
  }

  private Booking booking(long id, LocalDate sessionDate, int price) {
    Booking booking = new Booking();
    booking.setId(id);
    booking.setTrainer(trainer(1));
    booking.setMemberName("Member " + id);
    booking.setStatus(BookingStatus.BOOKED);
    booking.setSessionDate(sessionDate);
    booking.setStartTime(LocalTime.of(7, 0));
    booking.setPrice(price);
    return booking;
  }

  private static void assertStatus(Runnable action, HttpStatus status) {
    assertThatThrownBy(action::run)
        .isInstanceOfSatisfying(ApiException.class, ex -> assertThat(ex.getStatus()).isEqualTo(status));
  }

  private Booking cancel(Booking booking, String cancelledBy) {
    when(bookingRepository.findById(booking.getId())).thenReturn(Optional.of(booking));
    when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));
    return service.cancelBooking(booking.getId(), cancelledBy);
  }

  @Test
  void cancel_memberOneDayAhead_charges30Percent() {
    Booking booking = booking(1, TODAY.plusDays(1), 220000);

    Booking result = cancel(booking, "MEMBER");

    assertThat(result.getStatus()).isEqualTo(BookingStatus.CANCELLED);
    assertThat(result.getCancelFee()).isEqualTo(66000);
    assertThat(result.getRefundAmount()).isEqualTo(154000);
    assertThat(result.getCancelledBy()).isEqualTo(CancelledBy.MEMBER);
    assertThat(result.getCancelledDate()).isEqualTo(TODAY);
    verify(bookingRepository).save(booking);
  }

  @Test
  void cancel_memberTwoDaysAhead_charges30Percent() {
    Booking booking = booking(2, TODAY.plusDays(2), 220000);

    Booking result = cancel(booking, "MEMBER");

    assertThat(result.getCancelFee()).isEqualTo(66000);
    assertThat(result.getRefundAmount()).isEqualTo(154000);
  }

  @Test
  void cancel_memberThreeDaysAhead_chargesNothingAndRefundsPrice() {
    Booking booking = booking(3, TODAY.plusDays(3), 220000);

    Booking result = cancel(booking, "MEMBER");

    assertThat(result.getCancelFee()).isZero();
    assertThat(result.getRefundAmount()).isEqualTo(220000);
  }

  @Test
  void cancel_memberSameDay_charges50Percent() {
    Booking booking = booking(4, TODAY, 220000);

    Booking result = cancel(booking, "MEMBER");

    assertThat(result.getCancelFee()).isEqualTo(110000);
    assertThat(result.getRefundAmount()).isEqualTo(110000);
  }

  @Test
  void cancel_memberPastDateNoShow_charges50Percent() {
    Booking booking = booking(5, TODAY.minusDays(3), 250000);

    Booking result = cancel(booking, "MEMBER");

    assertThat(result.getCancelFee()).isEqualTo(125000);
    assertThat(result.getRefundAmount()).isEqualTo(125000);
    assertThat(result.getStatus()).isEqualTo(BookingStatus.CANCELLED);
    assertThat(result.getCancelledBy()).isEqualTo(CancelledBy.MEMBER);
    assertThat(result.getCancelledDate()).isEqualTo(TODAY);
  }

  @Test
  void cancel_member_roundsFeeToNearestThousand() {
    Booking booking = booking(6, TODAY.plusDays(1), 175000);

    Booking result = cancel(booking, "MEMBER");

    assertThat(result.getCancelFee()).isEqualTo(53000);
    assertThat(result.getRefundAmount()).isEqualTo(122000);
  }

  @Test
  void cancel_member_doesNotRefundRescheduleFee() {
    Booking booking = booking(7, TODAY.plusDays(1), 220000);
    booking.setRescheduleFee(45000);

    Booking result = cancel(booking, "MEMBER");

    assertThat(result.getCancelFee()).isEqualTo(66000);
    assertThat(result.getRefundAmount()).isEqualTo(154000);
  }

  @Test
  void cancel_gym_refundsPriceAndRescheduleFee() {
    Booking booking = booking(8, TODAY.plusDays(1), 150000);
    booking.setRescheduleFee(45000);

    Booking result = cancel(booking, "GYM");

    assertThat(result.getStatus()).isEqualTo(BookingStatus.CANCELLED);
    assertThat(result.getCancelFee()).isZero();
    assertThat(result.getRefundAmount()).isEqualTo(195000);
    assertThat(result.getCancelledBy()).isEqualTo(CancelledBy.GYM);
    assertThat(result.getCancelledDate()).isEqualTo(TODAY);
  }

  @Test
  void cancel_invalidCancelledBy_throws400() {
    Booking booking = booking(9, TODAY.plusDays(5), 220000);
    when(bookingRepository.findById(9L)).thenReturn(Optional.of(booking));

    assertStatus(() -> service.cancelBooking(9L, null), HttpStatus.BAD_REQUEST);
    assertStatus(() -> service.cancelBooking(9L, ""), HttpStatus.BAD_REQUEST);
    assertStatus(() -> service.cancelBooking(9L, "OTHER"), HttpStatus.BAD_REQUEST);
  }

  @Test
  void cancel_checkedInBooking_throws409() {
    Booking booking = booking(10, TODAY.plusDays(1), 220000);
    booking.setStatus(BookingStatus.CHECKED_IN);
    when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));

    assertStatus(() -> service.cancelBooking(10L, "MEMBER"), HttpStatus.CONFLICT);
  }

  @Test
  void cancel_alreadyCancelledBooking_throws409() {
    Booking booking = booking(11, TODAY.plusDays(1), 220000);
    booking.setStatus(BookingStatus.CANCELLED);
    when(bookingRepository.findById(11L)).thenReturn(Optional.of(booking));

    assertStatus(() -> service.cancelBooking(11L, "MEMBER"), HttpStatus.CONFLICT);
  }

  @Test
  void cancel_notFound_throws404() {
    when(bookingRepository.findById(9999L)).thenReturn(Optional.empty());

    assertStatus(() -> service.cancelBooking(9999L, "MEMBER"), HttpStatus.NOT_FOUND);
  }
}
