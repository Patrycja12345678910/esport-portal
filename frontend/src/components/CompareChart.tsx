import type { Compare } from '../types/Compare'

import {BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer} from 'recharts'

interface CompareChartProps {comparison: Compare}

function CompareChart(props: CompareChartProps) {

    const chartData = [
        {
            team: props.comparison.team1.teamName,
            winRate: props.comparison.team1.winRate
        },
        {
            team: props.comparison.team2.teamName,
            winRate: props.comparison.team2.winRate
        }
    ]

    return (
        <div className="compare-chart">
            <h2>Porównanie procentu zwycięstw</h2>

            <ResponsiveContainer width="100%" height={300}>
                <BarChart data={chartData}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#343841" />

                    <XAxis
                        dataKey="team"
                        stroke="#F3F4F6"
                    />

                    <YAxis
                        domain={[0, 100]}
                        stroke="#F3F4F6"
                        tickFormatter={value => `${value}%`}
                    />

                    <Tooltip
                        contentStyle={{
                            backgroundColor: "#20232b",
                            border: "1px solid #343841",
                            color: "#F3F4F6"
                        }}
                        cursor={{ fill: "#ffffff10" }}
                    />

                    <Bar
                        dataKey="winRate"
                        name="Procent zwycięstw (%)"
                        fill="#D4AF37"
                        barSize={60}
                    />
                </BarChart>
            </ResponsiveContainer>

        </div>
    )
}

export default CompareChart