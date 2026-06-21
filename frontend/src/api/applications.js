import { client } from '@/api/client';

// 신청·심사 API(7·9·10·12장).

// 신청 생성 — 신청자
export async function createApplication(payload) {
  const body = await client.post('/applications', payload);
  return body.data; // { applicationId }
}

// 내 신청 목록 — 신청자
export async function fetchMyApplications() {
  const body = await client.get('/applications/my');
  return body.data; // ApplicationSummary[]
}

// 접수 목록(서버 페이징·정렬·필터) — 심사자/관리자
export async function searchApplications(condition) {
  const body = await client.get('/applications', { params: condition });
  return body; // ListResult 전체(data + page/size/totalElements/totalPages)
}

// 심사 현황 KPI — 심사자/관리자
export async function fetchStats() {
  const body = await client.get('/applications/stats');
  return body.data; // StatusCount[]
}

// 신청 상세(이력·파일·가능액션 포함)
export async function fetchApplication(applicationId) {
  const body = await client.get(`/applications/${applicationId}`);
  return body.data;
}

// 상태 전이(승인·반려·보완요청·보완제출 등)
export async function transitionApplication(applicationId, { action, comment }) {
  return client.post(`/applications/${applicationId}/transitions`, { action, comment });
}
