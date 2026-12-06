package ma.fstt.atelier6.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionDTO {
    private Long id;

    @NotBlank(message = "Le code de la permission est obligatoire")
    private String code;

    private String description;
}
