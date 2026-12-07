export type PersonType = 'PHYSIQUE' | 'MORALE';
export type TransferType = 'NORMAL' | 'INSTANTANE';
export type TransferStatus = 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED';

export interface Beneficiary {
  id: string;
  nom: string;
  prenom: string;
  rib: string;
  type: PersonType;
}

export interface BeneficiaryRequest {
  nom: string;
  prenom: string;
  rib: string;
  type: PersonType;
}

export interface AllBeneficiariesResponse {
  beneficiaries: Beneficiary[];
}

export interface Transfer {
  id: string;
  beneficiaryId: string;
  sourceRib: string;
  montant: number;
  description: string;
  date: string;
  type: TransferType;
  status: TransferStatus;
}

export interface CreateTransferRequest {
  beneficiaryId: string;
  sourceRib: string;
  montant: number;
  description: string;
  type: TransferType;
}

export interface AllTransfersResponse {
  transfers: Transfer[];
}

export interface ChatMessage {
  sender: 'user' | 'bot';
  text: string;
}
