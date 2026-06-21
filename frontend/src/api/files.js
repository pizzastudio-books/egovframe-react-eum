import { client } from '@/api/client';
import { useAuthStore } from '@/store/authStore';

// 첨부파일 API(11장).

// 증빙서류 업로드(진행률 콜백 지원)
export async function uploadFile(applicationId, docType, file, onProgress) {
  const form = new FormData();
  form.append('file', file);
  const body = await client.post(`/applications/${applicationId}/files`, form, {
    params: { docType },
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress: (e) => {
      if (onProgress && e.total) {
        onProgress(Math.round((e.loaded / e.total) * 100));
      }
    },
  });
  return body.data; // AttachFile
}

export async function fetchFiles(applicationId) {
  const body = await client.get(`/applications/${applicationId}/files`);
  return body.data; // AttachFile[]
}

// 다운로드: 인증 토큰이 필요하므로 fetch로 blob을 받아 저장한다.
export async function downloadFile(fileId, origName) {
  const token = useAuthStore.getState().accessToken;
  const base = import.meta.env.VITE_API_BASE_URL;
  const res = await fetch(`${base}/files/${fileId}/download`, {
    headers: token ? { Authorization: `Bearer ${token}` } : {},
  });
  if (!res.ok) {
    throw new Error('파일을 내려받지 못했습니다.');
  }
  const blob = await res.blob();
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = origName ?? `file-${fileId}`;
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
}
