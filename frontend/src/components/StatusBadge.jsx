import { STATUS_COLORS } from '@/lib/format';

// 신청 상태 배지. 색을 구분하기 어려운 사용자를 위해 라벨 텍스트를 함께 표시한다.
export default function StatusBadge({ status, label }) {
  const color = STATUS_COLORS[status] ?? '#4b5563';
  return (
    <span
      style={{
        display: 'inline-block',
        padding: '2px 10px',
        borderRadius: 12,
        fontSize: 13,
        fontWeight: 600,
        color: '#fff',
        backgroundColor: color,
      }}
    >
      {label ?? status}
    </span>
  );
}
