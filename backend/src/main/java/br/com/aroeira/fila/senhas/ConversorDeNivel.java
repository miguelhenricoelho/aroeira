package br.com.aroeira.fila.senhas;

import br.com.aroeira.fila.filas.Nivel;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Guarda o nível como número (0 a 3), que é o que ordena a fila P no banco. */
@Converter
public class ConversorDeNivel implements AttributeConverter<Nivel, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Nivel nivel) {
        return nivel == null ? null : nivel.codigo();
    }

    @Override
    public Nivel convertToEntityAttribute(Integer codigo) {
        return codigo == null ? null : Nivel.doCodigo(codigo);
    }
}
