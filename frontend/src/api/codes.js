import { client } from '@/api/client';

// 공통코드 API. 조회 결과는 useCommonCodes에서 캐시한다.
export async function fetchCodes(codeGroup, parentCode) {
  const body = await client.get(`/common-codes/${codeGroup}`, {
    params: parentCode ? { parentCode } : undefined,
  });
  return body.data; // CommonCode[]
}
