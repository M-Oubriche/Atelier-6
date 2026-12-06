package ma.fstt.atelier6.dto;

import lombok.*;

import java.util.List;

/**
 * Input GraphQL pour la création ou la mise à jour d'un utilisateur.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserInput {
    private String username;
    private String email;
    private String password;
    private Boolean enabled;
    private List<Long> profileIds;
}
