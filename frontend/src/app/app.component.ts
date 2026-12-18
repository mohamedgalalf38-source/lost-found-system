import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';

interface Item {
  id: number;
  title: string;
  description: string;
  category: string;
  location: string;
  type: 'LOST' | 'FOUND';
  status: string;
  ownerName: string;
  imageUrl?: string;
  eventDate?: string;
}

interface Claim {
  id: number;
  message: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  itemId: number;
  itemTitle: string;
  claimantName: string;
  createdAt: string;
}

interface ItemForm {
  title: string;
  description: string;
  category: string;
  location: string;
  imageUrl: string;
  eventDate: string;
  type: 'LOST' | 'FOUND';
}

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
})
export class AppComponent implements OnInit {
  private readonly api = 'http://localhost:8080/api';

  token = localStorage.getItem('token') || '';
  email = '';
  password = '';
  fullName = '';
  message = '';
  error = '';
  keyword = '';
  showRegister = false;

  items: Item[] = [];
  myClaims: Claim[] = [];
  receivedClaims: Claim[] = [];

  form: ItemForm = {
    title: '',
    description: '',
    category: '',
    location: '',
    imageUrl: '',
    eventDate: '',
    type: 'LOST',
  };

  constructor(private readonly http: HttpClient) {}

  ngOnInit(): void {
    this.loadItems();
    if (this.token) {
      this.loadMyClaims();
      this.loadReceivedClaims();
    }
  }

  login(): void {
    this.error = '';
    this.http
      .post<any>(`${this.api}/auth/login`, {
        email: this.email,
        password: this.password,
      })
      .subscribe({
        next: (response) => {
          this.token = response.token;
          localStorage.setItem('token', response.token);
          this.message = 'Logged in successfully';
          this.loadItems();
          this.loadMyClaims();
          this.loadReceivedClaims();
        },
        error: (error) => {
          this.error = error.error?.error || 'Login failed';
        },
      });
  }

  register(): void {
    this.error = '';
    this.http
      .post<any>(`${this.api}/auth/register`, {
        fullName: this.fullName,
        email: this.email,
        password: this.password,
      })
      .subscribe({
        next: () => {
          this.message = 'Account created. Please log in.';
          this.showRegister = false;
        },
        error: (error) => {
          this.error = error.error?.error || 'Registration failed';
        },
      });
  }

  logout(): void {
    localStorage.removeItem('token');
    this.token = '';
    this.myClaims = [];
    this.receivedClaims = [];
    this.message = 'Logged out';
  }

  loadItems(): void {
    this.http.get<Item[]>(`${this.api}/items`).subscribe({
      next: (items) => (this.items = items),
      error: () => (this.items = []),
    });
  }

  search(): void {
    const url = this.keyword
      ? `${this.api}/items/search?keyword=${encodeURIComponent(this.keyword)}`
      : `${this.api}/items`;

    this.http.get<Item[]>(url).subscribe({
      next: (items) => (this.items = items),
      error: () => (this.error = 'Could not load items'),
    });
  }

  createItem(): void {
    this.error = '';
    this.http.post<Item>(`${this.api}/items`, this.form).subscribe({
      next: () => {
        this.message = 'Item posted successfully';
        this.loadItems();
      },
      error: (error) => {
        this.error = error.error?.error || 'Could not post item';
      },
    });
  }

  claim(item: Item): void {
    const details = prompt(
      'Write details that prove this item belongs to you:',
    );
    if (!details) {
      return;
    }

    this.error = '';
    this.http
      .post<Claim>(`${this.api}/claims/items/${item.id}`, { message: details })
      .subscribe({
        next: () => {
          this.message = 'Claim submitted (PENDING)';
          this.loadMyClaims();
        },
        error: (error) => {
          this.error = error.error?.error || 'Could not submit claim';
        },
      });
  }

  loadMyClaims(): void {
    this.http.get<Claim[]>(`${this.api}/claims/my-claims`).subscribe({
      next: (claims) => (this.myClaims = claims),
      error: () => (this.myClaims = []),
    });
  }

  loadReceivedClaims(): void {
    this.http.get<Claim[]>(`${this.api}/claims/received`).subscribe({
      next: (claims) => (this.receivedClaims = claims),
      error: () => (this.receivedClaims = []),
    });
  }

  approveClaim(claim: Claim): void {
    const confirmed = confirm(
      `Confirm that "${claim.itemTitle}" has been handed to its owner?`,
    );
    if (!confirmed) {
      return;
    }

    this.error = '';
    this.http
      .put<Claim>(`${this.api}/claims/${claim.id}/approve`, {})
      .subscribe({
        next: () => {
          this.message = 'Claim approved. The item is now RETURNED.';
          this.loadReceivedClaims();
          this.loadItems();
        },
        error: (error) => {
          this.error = error.error?.error || 'Could not approve claim';
        },
      });
  }

  rejectClaim(claim: Claim): void {
    this.error = '';
    this.http
      .put<Claim>(`${this.api}/claims/${claim.id}/reject`, {})
      .subscribe({
        next: () => {
          this.message = 'Claim rejected';
          this.loadReceivedClaims();
        },
        error: (error) => {
          this.error = error.error?.error || 'Could not reject claim';
        },
      });
  }
}
