export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export interface Account {
  accountNumber: string;
  customerId: number;
  accountType: string;
  balance: number;
  status: string;
  currency: string;
  branchCode?: string;
  createdAt: string;
}

export interface CreateAccountRequest {
  customerId: number;
  accountType: string;
  currency: string;
  initialDeposit: number;
  branchCode?: string;
}

export interface Transaction {
  transactionId: string;
  referenceNumber: string;
  sourceAccountNumber?: string;
  targetAccountNumber?: string;
  customerId: number;
  amount: number;
  type: string;
  status: string;
  description: string;
  createdAt: string;
}

export interface FundTransferRequest {
  sourceAccountNumber: string;
  targetAccountNumber: string;
  amount: number;
  description?: string;
}

export interface DepositRequest {
  accountNumber: string;
  amount: number;
  description?: string;
}

export interface WithdrawalRequest {
  accountNumber: string;
  amount: number;
  description?: string;
}

export interface NotificationLog {
  id: string;
  customerId: number;
  recipient: string;
  title: string;
  message: string;
  channel: string;
  status: string;
  timestamp: string;
}

export interface AuditRecord {
  id: string;
  serviceName: string;
  action: string;
  entityType: string;
  entityId: string;
  customerId: number;
  status: string;
  details: string;
  timestamp: string;
}

export interface ChatRequest {
  message: string;
  customerId?: number;
  accountNumber?: string;
}

export interface ChatResponse {
  reply: string;
  intent: string;
  suggestedAction: string;
  timestamp: string;
}

export interface SpendingInsight {
  customerId: number;
  totalSpent: number;
  totalReceived: number;
  netCashFlow: number;
  categoryBreakdown: { [key: string]: number };
  financialHealthScore: string;
  recommendations: string[];
}
