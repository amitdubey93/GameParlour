package io.h2o.GameParlour.model;

import io.h2o.GameParlour.dto.DateWiseSalesAmount;
import io.h2o.GameParlour.dto.SalesAmount;
import io.h2o.GameParlour.dto.SalesReport;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "game_sessions")

@NamedNativeQuery(
    name = "getDateWiseSalesReport",
    query =
    """
        SELECT
            t.game_system_id as systemId,
            s.system_name as systemName,
            SUM(CASE WHEN t.payment_type = 'upi' THEN t.total_amount ELSE 0 END) AS upiAmount,
            SUM(CASE WHEN t.payment_type = 'cash' THEN t.total_amount ELSE 0 END) AS cashAmount,
            SUM(t.total_amount) AS totalAmount
        FROM
            game_sessions t
        INNER JOIN
            game_systems s ON t.game_system_id = s.id
        WHERE
            DATE(t.start_time) = DATE(:reportDate)
        GROUP BY
            t.game_system_id, s.system_name
        UNION ALL
        SELECT
            9999 AS systemId,
            'Total' AS systemName,
            SUM(CASE WHEN payment_type = 'upi' THEN total_amount ELSE 0 END) AS upiAmount,
            SUM(CASE WHEN payment_type = 'cash' THEN total_amount ELSE 0 END) AS cashAmount,
            SUM(total_amount) AS totalAmount
        FROM
            game_sessions
        WHERE
            DATE(start_time) = DATE(:reportDate)
        ORDER BY
            systemId;
    """,
    resultSetMapping = "result"
)
@NamedNativeQuery(
        name = "getMonthWiseSalesReport",
        query =
        """
            SELECT
                t.game_system_id as systemId,
                s.system_name as systemName,
                SUM(CASE WHEN t.payment_type = 'upi' THEN t.total_amount ELSE 0 END) AS upiAmount,
                SUM(CASE WHEN t.payment_type = 'cash' THEN t.total_amount ELSE 0 END) AS cashAmount,
                SUM(t.total_amount) AS totalAmount
            FROM
                game_sessions t
            INNER JOIN
                game_systems s ON t.game_system_id = s.id
            WHERE
                YEAR(t.start_time) = YEAR(:reportDate)
                AND MONTH(t.start_time) = MONTH(:reportDate)
            GROUP BY
                t.game_system_id, s.system_name
            UNION ALL
            SELECT
                9999 AS systemId,
                'Total' AS systemName,
                SUM(CASE WHEN payment_type = 'upi' THEN total_amount ELSE 0 END) AS upiAmount,
                SUM(CASE WHEN payment_type = 'cash' THEN total_amount ELSE 0 END) AS cashAmount,
                SUM(total_amount) AS totalAmount
            FROM
                game_sessions
            WHERE
                YEAR(start_time) = YEAR(:reportDate)
                AND MONTH(start_time) = MONTH(:reportDate)
            ORDER BY
                systemId;
        """,
        resultSetMapping = "result"
)
@SqlResultSetMapping(
        name = "result",
        classes = @ConstructorResult(
                targetClass = SalesReport.class,
                columns = {

                        @ColumnResult(name = "systemId", type = Long.class),
                        @ColumnResult(name = "systemName", type = String.class),
                        @ColumnResult(name = "upiAmount", type = Double.class),
                        @ColumnResult(name = "cashAmount", type = Double.class),
                        @ColumnResult(name = "totalAmount", type = Double.class)
                }
        )
)

@NamedNativeQuery(
        name = "getDailySalesAmounts",
        query =
                """
                    select round(sum(total_amount)) as salesAmount, DATE(start_time) as salesDate
                    from game_sessions
                    WHERE DATE(start_time) BETWEEN CURDATE() - INTERVAL 1 MONTH AND CURDATE()
                    group by DATE(start_time)
                    order by salesDate;
                """,
        resultSetMapping = "result2"
)
@NamedNativeQuery(
        name = "getMonthlySalesAmounts",
        query =
                """
                    select sum(total_amount) as salesAmount, date_format(start_time,'%Y-%m') as salesDate
                    from game_sessions
                    WHERE DATE(start_time) BETWEEN CURDATE() - INTERVAL 11 MONTH AND CURDATE()
                    group by date_format(start_time,'%Y-%m')
                    order by salesDate;
                """,
        resultSetMapping = "result2"
)
@SqlResultSetMapping(
        name = "result2",
        classes = @ConstructorResult(
                targetClass = SalesAmount.class,
                columns = {
                        @ColumnResult(name = "salesAmount", type = Double.class),
                        @ColumnResult(name = "salesDate", type = String.class),
                }
        )
)

@NamedNativeQuery(
        name = "getDateWiseMonthlySalesReport",
        query =
                """
                    SELECT
                        date(start_time) as reportDate,
                        SUM(CASE WHEN payment_type = 'upi' THEN total_amount ELSE 0 END) AS upiAmount,
                        SUM(CASE WHEN payment_type = 'cash' THEN total_amount ELSE 0 END) AS cashAmount,
                        SUM(total_amount) AS totalAmount
                    FROM
                        game_sessions
                    WHERE
                        YEAR(start_time) = YEAR(:reportDate)
                        AND MONTH(start_time) = MONTH(:reportDate)
                    GROUP BY
                        date(start_time);
                """,
        resultSetMapping = "result3"
)
@SqlResultSetMapping(
        name = "result3",
        classes = @ConstructorResult(
                targetClass = DateWiseSalesAmount.class,
                columns = {
                        @ColumnResult(name = "reportDate", type = LocalDate.class),
                        @ColumnResult(name = "upiAmount", type = Double.class),
                        @ColumnResult(name = "cashAmount", type = Double.class),
                        @ColumnResult(name = "totalAmount", type = Double.class)
                }
        )
)
public class GameSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    @ManyToOne
//    @JoinColumn(name = "game_system_id", nullable = false)
//    private GameSystem gameSystem;

    private Long gameSystemId;

    @Transient
    private String gameSystemName;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column
    private LocalDateTime endTime;

    @Column
    private String duration;

    @Column
    private String customerName;

    @Column
    private String paymentType;

    @Column
    private Integer coinsUsed;
    // For arcade machines

    @Column
    private Double totalAmount;

    @Column
    private String createdBy;

    public GameSession(Long id, LocalDateTime startTime, String customerName, String createdBy) {
        this.gameSystemId = id;
        this.startTime = startTime;
        this.customerName = customerName;
        this.createdBy = createdBy;
    }
}