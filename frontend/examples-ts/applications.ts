// 타입을 입힌 신청 API(16장 샘플). 본문 JS의 api/applications.js를 TypeScript로 옮기면 이렇게 된다.
// 응답 래퍼가 제네릭이라, 호출부에서 data의 모양이 자동으로 추론된다.
import type { ApplicationSummary, ListResult, SingleResult } from './types';

// 실제로는 axios 인스턴스를 쓰지만, 샘플에서는 타입만 보이도록 fetch로 최소화한다.
async function get<T>(url: string): Promise<T> {
  const res = await fetch(url);
  return (await res.json()) as T;
}

export async function fetchMyApplications(): Promise<ApplicationSummary[]> {
  const body = await get<ListResult<ApplicationSummary>>('/api/v1/applications/my');
  return body.data;
}

export async function fetchApplicationStatusLabel(applicationId: number): Promise<string> {
  const body = await get<SingleResult<ApplicationSummary>>(`/api/v1/applications/${applicationId}`);
  // body.data가 ApplicationSummary로 추론되므로 statusLabel 접근이 타입 검사를 통과한다.
  return body.data.statusLabel;
}
