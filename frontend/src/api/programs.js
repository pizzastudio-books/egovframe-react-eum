import { client } from '@/api/client';

// 지원사업 API(5·6장).
export async function fetchPrograms(programType) {
  const body = await client.get('/support-programs', {
    params: programType ? { programType } : undefined,
  });
  return body.data; // SupportProgram[]
}

export async function fetchProgram(programId) {
  const body = await client.get(`/support-programs/${programId}`);
  return body.data;
}
