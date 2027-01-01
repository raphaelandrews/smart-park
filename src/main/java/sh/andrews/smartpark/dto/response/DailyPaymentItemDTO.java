package sh.andrews.smartpark.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public class DailyPaymentItemDTO {

    @JsonProperty("data")
    private LocalDate date;
    @JsonProperty("quantidade")
    private Long quantity;
    @JsonProperty("valorTotal")
    private BigDecimal totalAmount;
}
