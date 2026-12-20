import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  ApiResponse,
  Account,
  CreateAccountRequest,
  Transaction,
  FundTransferRequest,
  DepositRequest,
  WithdrawalRequest,
  NotificationLog,
  AuditRecord,
  ChatRequest,
  ChatResponse,
  SpendingInsight
} from '../models/bank.models';

@Injectable({
  providedIn: 'root'
})
export class BankService {
  private readonly gatewayUrl = 'http://localhost:8080/api/v1';

  constructor(private http: HttpClient) {}

  // Account endpoints
  getAccountsByCustomer(customerId: number): Observable<ApiResponse<Account[]>> {
    return this.http.get<ApiResponse<Account[]>>(`${this.gatewayUrl}/accounts/customer/${customerId}`);
  }

  getAccountDetails(accountNumber: string): Observable<ApiResponse<Account>> {
    return this.http.get<ApiResponse<Account>>(`${this.gatewayUrl}/accounts/${accountNumber}`);
  }

  createAccount(request: CreateAccountRequest): Observable<ApiResponse<Account>> {
    return this.http.post<ApiResponse<Account>>(`${this.gatewayUrl}/accounts`, request);
  }

  // Transaction endpoints
  getTransactionsByAccount(accountNumber: string): Observable<ApiResponse<Transaction[]>> {
    return this.http.get<ApiResponse<Transaction[]>>(`${this.gatewayUrl}/transactions/account/${accountNumber}`);
  }

  getTransactionsByCustomer(customerId: number): Observable<ApiResponse<Transaction[]>> {
    return this.http.get<ApiResponse<Transaction[]>>(`${this.gatewayUrl}/transactions/customer/${customerId}`);
  }

  transferFunds(request: FundTransferRequest): Observable<ApiResponse<Transaction>> {
    return this.http.post<ApiResponse<Transaction>>(`${this.gatewayUrl}/transfers`, request);
  }

  deposit(request: DepositRequest): Observable<ApiResponse<Transaction>> {
    return this.http.post<ApiResponse<Transaction>>(`${this.gatewayUrl}/transactions/deposit`, request);
  }

  withdraw(request: WithdrawalRequest): Observable<ApiResponse<Transaction>> {
    return this.http.post<ApiResponse<Transaction>>(`${this.gatewayUrl}/transactions/withdraw`, request);
  }

  // Notification endpoints
  getNotificationsByCustomer(customerId: number): Observable<ApiResponse<NotificationLog[]>> {
    return this.http.get<ApiResponse<NotificationLog[]>>(`${this.gatewayUrl}/notifications/customer/${customerId}`);
  }

  // Audit endpoints
  getAuditLogsByCustomer(customerId: number): Observable<ApiResponse<AuditRecord[]>> {
    return this.http.get<ApiResponse<AuditRecord[]>>(`${this.gatewayUrl}/audit/customer/${customerId}`);
  }

  // Spring AI Advisor endpoints
  sendAiChat(request: ChatRequest): Observable<ApiResponse<ChatResponse>> {
    return this.http.post<ApiResponse<ChatResponse>>(`${this.gatewayUrl}/ai/chat`, request);
  }

  getSpendingInsights(customerId: number): Observable<ApiResponse<SpendingInsight>> {
    return this.http.get<ApiResponse<SpendingInsight>>(`${this.gatewayUrl}/ai/insights/customer/${customerId}`);
  }
}
