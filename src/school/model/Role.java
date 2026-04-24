package school.model;

import java.io.Serial;
import java.io.Serializable;

/**
 * Perfil/permissÃµes do utilizador.
 *
 * <p>Atualmente usado sobretudo na UI para mostrar/ocultar funcionalidades (ex.: gestÃ£o de utilizadores).</p>
 */
public enum Role implements Serializable {
  ADMIN,
  STAFF
}

