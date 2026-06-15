import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.component.html'
})
export class LoginComponent {
  email = '';
  password = '';
  loading = false;
  error = '';
  notice = '';

  constructor(private auth: AuthService, private router: Router, private route: ActivatedRoute) {
    // Always show the login page on app open — clear any stale session.
    if (this.auth.isLoggedIn()) {
      this.auth.logout();
    }
    // Friendly notice when redirected here by an expired/invalid session.
    if (this.route.snapshot.queryParamMap.get('expired') === '1') {
      this.notice = 'Your session has expired. Please sign in again.';
    }
  }

  private readonly connErr = 'Could not connect to the server. Please try again later.';

  submit() {
    if (!this.email || !this.password) { this.error = 'Please fill all fields'; return; }
    this.loading = true; this.error = '';
    this.auth.login({ email: this.email, password: this.password }).subscribe({
      next: res => {
        this.loading = false;
        if (res.success) this.redirect();
        else this.error = res.message;
      },
      error: err => {
        this.loading = false;
        this.error = err.error?.message || this.connErr;
      }
    });
  }

  private redirect() {
    const role = this.auth.getRole();
    if (role === 'OWNER') this.router.navigate(['/owner/dashboard']);
    else if (role === 'TENANT') this.router.navigate(['/tenant/dashboard']);
  }
}
