import type { ReactNode } from 'react'

function ChartBox({ children }: { children?: ReactNode }) {
  return (
    <div data-recharts-stub style={{ width: 400, height: 300 }}>
      {children}
    </div>
  )
}

function Noop() {
  return null
}

export const ResponsiveContainer = ChartBox
export const BarChart = ChartBox
export const PieChart = ChartBox
export const ComposedChart = ChartBox
export const CartesianGrid = Noop
export const XAxis = Noop
export const YAxis = Noop
export const Tooltip = Noop
export const Legend = Noop
export const Bar = Noop
export const Cell = Noop
export const Pie = Noop
export const Area = Noop
