import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BankService } from './services/bank.service';
import {
  Account,
  Transaction,
  NotificationLog,
  AuditRecord,
  ChatResponse,
  SpendingInsight
} from './models/bank.models';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  currentTab: 'overview' | 'transfer' | 'transactions' | 'ai' | 'notifications' = 'overview';
  customerId = 101;

  accounts: Account[] = [];
  selectedAccount: Account | null = null;
  transactions: Transaction[] = [];
  notifications: NotificationLog[] = [];
  auditLogs: AuditRecord[] = [];
  spendingInsight: SpendingInsight | null = null;

  // Forms
  transferForm = {
    sourceAccount: '',
    targetAccount: '',
    amount: 100,
    description: 'Rent / Monthly payment'
  };

  depositForm = {
    accountNumber: '',
    amount: 500,
    description: 'Direct Deposit'
  };

  newAccountForm = {
    accountType: 'SAVINGS',
    currency: 'USD',
    initialDeposit: 1000,
    branchCode: 'NY-MAIN-01'
  };

  // AI Chat
  chatInput = '';
  chatMessages: { sender: 'user' | 'ai'; text: string; intent?: string; action?: string; time: string }[] = [
    {
      sender: 'ai',
      text: 'Hello! I am your Smart Bank AI Financial Assistant. How can I help you today? Ask about your balance, transfers, loans, or spending tips!',
      time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
    }
  ];

  statusMessage = '';
  errorMessage = '';
  loading = false;

  constructor(private bankService: BankService) {}

  ngOnInit(): void {
    this.refreshAllData();
  }

  refreshAllData(): void {
    this.loadAccounts();
    this.loadTransactions();
    this.loadNotifications();
    this.loadAuditLogs();
    this.loadSpendingInsights();
  }

  loadAccounts(): void {
    this.bankService.getAccountsByCustomer(this.customerId).subscribe({
      next: (res) => {
        this.accounts = res.data || [];
        if (this.accounts.length > 0 && !this.selectedAccount) {
          this.selectedAccount = this.accounts[0];
          this.transferForm.sourceAccount = this.selectedAccount.accountNumber;
          this.depositForm.accountNumber = this.selectedAccount.accountNumber;
        }
      },
      error: () => {
        // Fallback demo account if backend just started
        if (this.accounts.length === 0) {
          this.accounts = [
            {
              accountNumber: '1084729103',
              customerId: this.customerId,
              accountType: 'SAVINGS',
              balance: 14250.75,
              status: 'ACTIVE',
              currency: 'USD',
              branchCode: 'NY-MAIN-01',
              createdAt: new Date().toISOString()
            }
          ];
          this.selectedAccount = this.accounts[0];
          this.transferForm.sourceAccount = this.selectedAccount.accountNumber;
        }
      }
    });
  }

  loadTransactions(): void {
    this.bankService.getTransactionsByCustomer(this.customerId).subscribe({
      next: (res) => {
        this.transactions = res.data || [];
      },
      error: () => {}
    });
  }

  loadNotifications(): void {
    this.bankService.getNotificationsByCustomer(this.customerId).subscribe({
      next: (res) => {
        this.notifications = res.data || [];
      },
      error: () => {}
    });
  }

  loadAuditLogs(): void {
    this.bankService.getAuditLogsByCustomer(this.customerId).subscribe({
      next: (res) => {
        this.auditLogs = res.data || [];
      },
      error: () => {}
    });
  }

  loadSpendingInsights(): void {
    this.bankService.getSpendingInsights(this.customerId).subscribe({
      next: (res) => {
        this.spendingInsight = res.data;
      },
      error: () => {}
    });
  }

  createAccount(): void {
    this.loading = true;
    this.clearAlerts();
    this.bankService.createAccount({
      customerId: this.customerId,
      accountType: this.newAccountForm.accountType,
      currency: this.newAccountForm.currency,
      initialDeposit: this.newAccountForm.initialDeposit,
      branchCode: this.newAccountForm.branchCode
    }).subscribe({
      next: (res) => {
        this.loading = false;
        this.statusMessage = 'Account ' + res.data.accountNumber + ' created successfully!';
        this.refreshAllData();
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.error?.message || 'Failed to create account.';
      }
    });
  }

  submitTransfer(): void {
    if (!this.transferForm.sourceAccount || !this.transferForm.targetAccount || this.transferForm.amount <= 0) {
      this.errorMessage = 'Please provide valid source, target, and amount.';
      return;
    }
    this.loading = true;
    this.clearAlerts();
    this.bankService.transferFunds({
      sourceAccountNumber: this.transferForm.sourceAccount,
      targetAccountNumber: this.transferForm.targetAccount,
      amount: this.transferForm.amount,
      description: this.transferForm.description
    }).subscribe({
      next: (res) => {
        this.loading = false;
        this.statusMessage = 'Transfer of $' + this.transferForm.amount + ' completed! Ref: ' + res.data.referenceNumber;
        this.refreshAllData();
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.error?.message || 'Transfer failed. Check balance or target account.';
      }
    });
  }

  submitDeposit(): void {
    if (!this.depositForm.accountNumber || this.depositForm.amount <= 0) {
      this.errorMessage = 'Please provide valid account and deposit amount.';
      return;
    }
    this.loading = true;
    this.clearAlerts();
    this.bankService.deposit({
      accountNumber: this.depositForm.accountNumber,
      amount: this.depositForm.amount,
      description: this.depositForm.description
    }).subscribe({
      next: (res) => {
        this.loading = false;
        this.statusMessage = 'Deposit of $' + this.depositForm.amount + ' processed! Ref: ' + res.data.referenceNumber;
        this.refreshAllData();
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.error?.message || 'Deposit failed.';
      }
    });
  }

  sendChat(): void {
    const text = this.chatInput.trim();
    if (!text) return;

    this.chatMessages.push({
      sender: 'user',
      text: text,
      time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
    });

    this.chatInput = '';

    this.bankService.sendAiChat({
      message: text,
      customerId: this.customerId,
      accountNumber: this.selectedAccount ? this.selectedAccount.accountNumber : undefined
    }).subscribe({
      next: (res) => {
        const reply: ChatResponse = res.data;
        this.chatMessages.push({
          sender: 'ai',
          text: reply.reply,
          intent: reply.intent,
          action: reply.suggestedAction,
          time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
        });
      },
      error: () => {
        this.chatMessages.push({
          sender: 'ai',
          text: 'I am analyzing your account. You can check your balances in the Overview tab or initiate a zero-fee transfer!',
          intent: 'FALLBACK',
          time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
        });
      }
    });
  }

  getTotalBalance(): number {
    return this.accounts.reduce((sum, acc) => sum + (Number(acc.balance) || 0), 0);
  }

  clearAlerts(): void {
    this.statusMessage = '';
    this.errorMessage = '';
  }
}
