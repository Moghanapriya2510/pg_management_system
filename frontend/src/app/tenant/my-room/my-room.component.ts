import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { ElectricityBill, PGReview, RoomAssignment } from '../../core/models/models';

@Component({
  selector: 'app-my-room',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './my-room.component.html'
})
export class MyRoomComponent implements OnInit {
  assignment: RoomAssignment | null = null;
  loading = true;

  // Vacate-request modal state
  showVacateModal = false;
  vacateLeaveDate = '';   // YYYY-MM-DD
  vacateReason = '';
  vacateSaving = false;
  vacateError = '';

  cancelling = false;

  // Review modal state
  showReviewModal = false;
  myReview: PGReview | null = null;
  reviewRating = 5;
  reviewComment = '';
  reviewSaving = false;
  reviewError = '';
  reviewSavedMsg = '';

  // Electricity bills
  electricityBills: ElectricityBill[] = [];
  loadingBills = false;

  constructor(private api: ApiService) {}

  ngOnInit() {
    this.load();
    this.loadMyReview();
    this.loadElectricityBills();
  }

  load() {
    this.loading = true;
    this.api.getMyRoom().subscribe({
      next: r => { this.assignment = r.data || null; this.loading = false; },
      error: () => this.loading = false
    });
  }

  loadMyReview() {
    this.api.getMyReview().subscribe({
      next: r => { this.myReview = r.data || null; },
      error: () => {}
    });
  }

  loadElectricityBills() {
    this.loadingBills = true;
    this.api.getMyElectricityBills().subscribe({
      next: r => { this.electricityBills = r.data || []; this.loadingBills = false; },
      error: () => { this.loadingBills = false; }
    });
  }

  hasVacateRequest(): boolean {
    return !!this.assignment?.vacateRequestedAt;
  }

  openVacateModal() {
    const d = new Date();
    d.setDate(d.getDate() + 30);
    this.vacateLeaveDate = d.toISOString().slice(0, 10);
    this.vacateReason = '';
    this.vacateError = '';
    this.showVacateModal = true;
  }

  submitVacate() {
    if (!this.vacateLeaveDate) {
      this.vacateError = 'Please choose a leave date';
      return;
    }
    this.vacateSaving = true;
    this.vacateError = '';
    this.api.requestVacate(this.vacateLeaveDate, this.vacateReason || undefined).subscribe({
      next: () => {
        this.vacateSaving = false;
        this.showVacateModal = false;
        this.load();
      },
      error: (err) => {
        this.vacateSaving = false;
        this.vacateError = err.error?.message || 'Could not submit vacate request';
      }
    });
  }

  cancelVacate() {
    if (!confirm('Cancel your vacate request?')) return;
    this.cancelling = true;
    this.api.cancelVacateRequest().subscribe({
      next: () => { this.cancelling = false; this.load(); },
      error: (err) => { this.cancelling = false; this.vacateError = err.error?.message || 'Failed to cancel'; }
    });
  }

  // ── Review handlers ──
  openReviewModal() {
    this.reviewRating = this.myReview?.rating ?? 5;
    this.reviewComment = this.myReview?.comment ?? '';
    this.reviewError = '';
    this.reviewSavedMsg = '';
    this.showReviewModal = true;
  }

  setRating(r: number) { this.reviewRating = r; }

  submitReview() {
    if (!this.reviewRating || this.reviewRating < 1 || this.reviewRating > 5) {
      this.reviewError = 'Please pick a rating from 1 to 5';
      return;
    }
    this.reviewSaving = true;
    this.reviewError = '';
    this.api.submitMyReview(this.reviewRating, this.reviewComment || '').subscribe({
      next: r => {
        this.reviewSaving = false;
        this.myReview = r.data;
        this.reviewSavedMsg = '✓ Review saved — thank you!';
        setTimeout(() => { this.showReviewModal = false; this.reviewSavedMsg = ''; }, 1200);
      },
      error: (err) => {
        this.reviewSaving = false;
        this.reviewError = err.error?.message || 'Failed to submit review';
      }
    });
  }

  // ── Electricity bill helpers ──
  splitPerHead(amount: number): number {
    const cap = this.assignment?.room?.currentOccupancy ?? this.assignment?.room?.capacity ?? 1;
    return cap > 0 ? Math.round(amount / cap) : amount;
  }
}
