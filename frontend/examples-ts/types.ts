// TypeScript 진화 샘플(16장). 본문 앱은 순수 JS이고, 이 디렉터리는 "타입을 입히면 이렇게 된다"를 보여 준다.
// 백엔드 응답 래퍼(CommonResult/SingleResult/ListResult)를 제네릭 타입으로 옮긴 모습이다.

export interface CommonResult {
  success: boolean;
  code: number;
  message: string;
}

export interface SingleResult<T> extends CommonResult {
  data: T;
}

export interface ListResult<T> extends CommonResult {
  data: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export type ApplicationStatus =
  | 'RECEIVED'
  | 'UNDER_REVIEW'
  | 'SUPPLEMENT_REQUESTED'
  | 'SUPPLEMENTED'
  | 'APPROVED'
  | 'REJECTED'
  | 'GRANTED';

export interface ApplicationSummary {
  applicationId: number;
  programId: number;
  programName: string;
  bizName: string;
  ownerName: string;
  requestAmount: number;
  status: ApplicationStatus;
  statusLabel: string;
  createdAt: string;
}
