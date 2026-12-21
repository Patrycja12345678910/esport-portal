import type {RankingHistory} from '../types/RankingHistory'

import {LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer} from 'recharts'

interface RankingHistoryChartProps {history: RankingHistory[]}

function RankingHistoryChart(props: RankingHistoryChartProps) {
    return (
        <div className="ranking-history-chart">

            <ResponsiveContainer width="100%" height={350}>
                <LineChart data={props.history}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#343841" />

                    <XAxis
                        dataKey="date"
                        stroke="#F3F4F6"
                        tickFormatter={date =>
                            new Date(date).toLocaleDateString("pl-PL")
                        }
                    />

                    <YAxis
                        stroke="#F3F4F6"
                        domain={["auto", "auto"]}
                    />

                    <Tooltip
                        contentStyle={{
                            backgroundColor: "#20232b",
                            border: "1px solid #343841",
                            color: "#F3F4F6"
                        }}
                        labelFormatter={date =>
                            new Date(String(date)).toLocaleString("pl-PL")
                        }
                    />

                    <Line
                        type="linear"
                        dataKey="rating"
                        name="Rating ELO"
                        stroke="#D4AF37"
                        strokeWidth={2}
                        dot={true}
                    />
                </LineChart>
            </ResponsiveContainer>

        </div>
    )
}

export default RankingHistoryChart