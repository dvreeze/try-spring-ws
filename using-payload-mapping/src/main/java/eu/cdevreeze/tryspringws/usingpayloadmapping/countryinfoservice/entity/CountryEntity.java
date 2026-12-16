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
 * Country JPA entity.
 *
 * @author Chris de Vreeze
 */
@Entity(name = "Country")
public class CountryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "country_id_seq")
    @SequenceGenerator(name = "country_id_seq", sequenceName = "country_id_seq", allocationSize = 1)
    private Integer id;

    @Basic(optional = false)
    private String name;

    @Basic(optional = false)
    @Column(name = "alpha2code")
    @JdbcType(CharJdbcType.class)
    private String alpha2Code;

    @Basic(optional = false)
    @Column(name = "alpha3code")
    @JdbcType(CharJdbcType.class)
    private String alpha3Code;

    @Basic(optional = false)
    @Column(name = "numeric")
    private int numericCode;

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

    public String getAlpha2Code() {
        return alpha2Code;
    }

    public void setAlpha2Code(String alpha2Code) {
        this.alpha2Code = alpha2Code;
    }

    public String getAlpha3Code() {
        return alpha3Code;
    }

    public void setAlpha3Code(String alpha3Code) {
        this.alpha3Code = alpha3Code;
    }

    public int getNumericCode() {
        return numericCode;
    }

    public void setNumericCode(int numericCode) {
        this.numericCode = numericCode;
    }

    public static CountryEntity from(Integer id, String name, String alpha2Code, String alpha3Code, int numericCode) {
        CountryEntity entity = new CountryEntity();
        entity.setId(id);
        entity.setName(name);
        entity.setAlpha2Code(alpha2Code);
        entity.setAlpha3Code(alpha3Code);
        entity.setNumericCode(numericCode);
        return entity;
    }
}
