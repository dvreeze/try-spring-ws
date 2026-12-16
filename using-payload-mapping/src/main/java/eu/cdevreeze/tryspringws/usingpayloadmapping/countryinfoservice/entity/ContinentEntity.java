/*
 * Copyright 2026-2026 Chris de Vreeze
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.type.descriptor.jdbc.CharJdbcType;

/**
 * Continent JPA entity.
 *
 * @author Chris de Vreeze
 */
@Entity(name = "Continent")
public class ContinentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "continent_id_seq")
    @SequenceGenerator(name = "continent_id_seq", sequenceName = "continent_id_seq", allocationSize = 1)
    private Integer id;

    @Basic(optional = false)
    private String name;

    @Basic(optional = false)
    @JdbcType(CharJdbcType.class)
    private String code;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public static ContinentEntity from(Integer id, String name, String code) {
        ContinentEntity entity = new ContinentEntity();
        entity.setId(id);
        entity.setName(name);
        entity.setCode(code);
        return entity;
    }
}
