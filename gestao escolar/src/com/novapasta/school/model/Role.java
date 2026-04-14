package com.novapasta.school.model;

import java.io.Serial;
import java.io.Serializable;

/**
 * Perfil/permissões do utilizador.
 *
 * <p>Atualmente usado sobretudo na UI para mostrar/ocultar funcionalidades (ex.: gestão de utilizadores).</p>
 */
public enum Role implements Serializable {
  ADMIN,
  STAFF
}
