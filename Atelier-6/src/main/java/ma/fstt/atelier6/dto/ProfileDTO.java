package ma.fstt.atelier6.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileDTO {
    private Long id;

    @NotBlank(message = "Le nom du profil est obligatoire")
    private String name;

    private String description;
    private Set<PermissionDTO> permissions;
}
