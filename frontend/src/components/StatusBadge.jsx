export default function StatusBadge({ active }) {
  return active ? (
    <span className="badge-active">
      <span className="w-1.5 h-1.5 rounded-full bg-sf-success inline-block" />
      Active
    </span>
  ) : (
    <span className="badge-inactive">
      <span className="w-1.5 h-1.5 rounded-full bg-sf-danger inline-block" />
      Inactive
    </span>
  )
}
