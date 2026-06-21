import { client } from '@/api/client';

// 공통코드 API(11장). 한 번 받아 캐시하고 폼·필터·배지에서 재사용한다.
export async function fetchCodes(codeGroup, parentCode) {
  const body = await client.get(`/common-codes/${codeGroup}`, {
    params: parentCode ? { parentCode } : undefined,
  });
  return body.data; // CommonCode[]
}
