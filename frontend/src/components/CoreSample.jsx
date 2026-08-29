/**
 * CoreSample - the portal's one recurring signature element: a vertical
 * strip of layered bands evoking a borehole core sample / soil stratigraphy
 * log, which is literally what the Technical department's SPT and trial-pit
 * work produces. Used sparingly: once per landing card, once in the sidebar
 * mark, never as generic decoration elsewhere.
 */
export default function CoreSample({ tone = 'default', height = 64 }) {
  const bands = {
    default: ['#b8862d', '#8a7355', '#4c7a5e', '#2f5d75'],
    bd: ['#2f5d75', '#3f7290', '#5a8ba6', '#8ab0c4'],
    accounts: ['#4c7a5e', '#5f9273', '#7fab8d', '#a8c8b0'],
    technical: ['#b8862d', '#c79a4a', '#d4b06d', '#e2c893'],
  }[tone] || ['#b8862d', '#8a7355', '#4c7a5e', '#2f5d75'];

  const bandHeight = height / bands.length;

  return (
    <svg width="14" height={height} viewBox={`0 0 14 ${height}`} aria-hidden="true">
      <rect x="0" y="0" width="14" height={height} rx="2" fill="none" stroke="#d9dad2" />
      {bands.map((color, i) => (
        <rect
          key={color}
          x="1"
          y={i * bandHeight + 1}
          width="12"
          height={bandHeight - (i === bands.length - 1 ? 2 : 0)}
          fill={color}
        />
      ))}
    </svg>
  );
}
