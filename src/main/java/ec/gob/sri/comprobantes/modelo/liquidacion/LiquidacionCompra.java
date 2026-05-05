package ec.gob.sri.comprobantes.modelo.liquidacion;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlType;
import javax.xml.bind.annotation.XmlValue;

import ec.gob.sri.comprobantes.modelo.InfoTributaria;
import ec.gob.sri.comprobantes.modelo.factura.Impuesto;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"infoTributaria", "infoLiquidacionCompra", "detalles", "infoAdicional"})
@XmlRootElement(name = "liquidacionCompra")
public class LiquidacionCompra {

    @XmlElement(required = true)
    protected InfoTributaria infoTributaria;
    @XmlElement(required = true)
    protected InfoLiquidacionCompra infoLiquidacionCompra;
    @XmlElement(required = true)
    protected Detalles detalles;
    protected InfoAdicional infoAdicional;
    @XmlAttribute
    protected String id;
    @XmlAttribute
    @XmlSchemaType(name = "anySimpleType")
    protected String version;

    public InfoTributaria getInfoTributaria() {
        return infoTributaria;
    }

    public void setInfoTributaria(InfoTributaria value) {
        this.infoTributaria = value;
    }

    public InfoLiquidacionCompra getInfoLiquidacionCompra() {
        return infoLiquidacionCompra;
    }

    public void setInfoLiquidacionCompra(InfoLiquidacionCompra value) {
        this.infoLiquidacionCompra = value;
    }

    public Detalles getDetalles() {
        return detalles;
    }

    public void setDetalles(Detalles value) {
        this.detalles = value;
    }

    public InfoAdicional getInfoAdicional() {
        return infoAdicional;
    }

    public void setInfoAdicional(InfoAdicional value) {
        this.infoAdicional = value;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "fechaEmision", "dirEstablecimiento", "contribuyenteEspecial", "obligadoContabilidad",
            "tipoIdentificacionProveedor", "razonSocialProveedor", "identificacionProveedor", "direccionProveedor",
            "totalSinImpuestos", "totalDescuento", "codDocReembolso", "totalComprobantesReembolso",
            "totalBaseImponibleReembolso", "totalImpuestoReembolso", "totalConImpuestos", "importeTotal", "moneda", "pagos"
    })
    public static class InfoLiquidacionCompra {
        @XmlElement(required = true)
        protected String fechaEmision;
        protected String dirEstablecimiento;
        protected String contribuyenteEspecial;
        protected String obligadoContabilidad;
        @XmlElement(required = true)
        protected String tipoIdentificacionProveedor;
        @XmlElement(required = true)
        protected String razonSocialProveedor;
        @XmlElement(required = true)
        protected String identificacionProveedor;
        protected String direccionProveedor;
        @XmlElement(required = true)
        protected BigDecimal totalSinImpuestos;
        @XmlElement(required = true)
        protected BigDecimal totalDescuento;
        protected String codDocReembolso;
        protected BigDecimal totalComprobantesReembolso;
        protected BigDecimal totalBaseImponibleReembolso;
        protected BigDecimal totalImpuestoReembolso;
        @XmlElement(required = true)
        protected TotalConImpuestos totalConImpuestos;
        @XmlElement(required = true)
        protected BigDecimal importeTotal;
        protected String moneda;
        protected Pagos pagos;

        public String getFechaEmision() {
            return fechaEmision;
        }

        public void setFechaEmision(String fechaEmision) {
            this.fechaEmision = fechaEmision;
        }

        public String getDirEstablecimiento() {
            return dirEstablecimiento;
        }

        public void setDirEstablecimiento(String dirEstablecimiento) {
            this.dirEstablecimiento = dirEstablecimiento;
        }

        public String getContribuyenteEspecial() {
            return contribuyenteEspecial;
        }

        public void setContribuyenteEspecial(String contribuyenteEspecial) {
            this.contribuyenteEspecial = contribuyenteEspecial;
        }

        public String getObligadoContabilidad() {
            return obligadoContabilidad;
        }

        public void setObligadoContabilidad(String obligadoContabilidad) {
            this.obligadoContabilidad = obligadoContabilidad;
        }

        public String getTipoIdentificacionProveedor() {
            return tipoIdentificacionProveedor;
        }

        public void setTipoIdentificacionProveedor(String tipoIdentificacionProveedor) {
            this.tipoIdentificacionProveedor = tipoIdentificacionProveedor;
        }

        public String getRazonSocialProveedor() {
            return razonSocialProveedor;
        }

        public void setRazonSocialProveedor(String razonSocialProveedor) {
            this.razonSocialProveedor = razonSocialProveedor;
        }

        public String getIdentificacionProveedor() {
            return identificacionProveedor;
        }

        public void setIdentificacionProveedor(String identificacionProveedor) {
            this.identificacionProveedor = identificacionProveedor;
        }

        public String getDireccionProveedor() {
            return direccionProveedor;
        }

        public void setDireccionProveedor(String direccionProveedor) {
            this.direccionProveedor = direccionProveedor;
        }

        public BigDecimal getTotalSinImpuestos() {
            return totalSinImpuestos;
        }

        public void setTotalSinImpuestos(BigDecimal totalSinImpuestos) {
            this.totalSinImpuestos = totalSinImpuestos;
        }

        public BigDecimal getTotalDescuento() {
            return totalDescuento;
        }

        public void setTotalDescuento(BigDecimal totalDescuento) {
            this.totalDescuento = totalDescuento;
        }

        public TotalConImpuestos getTotalConImpuestos() {
            return totalConImpuestos;
        }

        public void setTotalConImpuestos(TotalConImpuestos totalConImpuestos) {
            this.totalConImpuestos = totalConImpuestos;
        }

        public BigDecimal getImporteTotal() {
            return importeTotal;
        }

        public void setImporteTotal(BigDecimal importeTotal) {
            this.importeTotal = importeTotal;
        }

        public String getMoneda() {
            return moneda;
        }

        public void setMoneda(String moneda) {
            this.moneda = moneda;
        }

        public Pagos getPagos() {
            return pagos;
        }

        public void setPagos(Pagos pagos) {
            this.pagos = pagos;
        }

        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {"totalImpuesto"})
        public static class TotalConImpuestos {
            @XmlElement(required = true)
            protected List<TotalImpuesto> totalImpuesto;

            public List<TotalImpuesto> getTotalImpuesto() {
                if (totalImpuesto == null) {
                    totalImpuesto = new ArrayList<>();
                }
                return totalImpuesto;
            }

            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {"codigo", "codigoPorcentaje", "descuentoAdicional", "baseImponible", "tarifa", "valor"})
            public static class TotalImpuesto {
                @XmlElement(required = true)
                protected String codigo;
                @XmlElement(required = true)
                protected String codigoPorcentaje;
                protected BigDecimal descuentoAdicional;
                @XmlElement(required = true)
                protected BigDecimal baseImponible;
                @XmlElement(required = true)
                protected BigDecimal tarifa;
                @XmlElement(required = true)
                protected BigDecimal valor;

                public String getCodigo() {
                    return codigo;
                }

                public void setCodigo(String codigo) {
                    this.codigo = codigo;
                }

                public String getCodigoPorcentaje() {
                    return codigoPorcentaje;
                }

                public void setCodigoPorcentaje(String codigoPorcentaje) {
                    this.codigoPorcentaje = codigoPorcentaje;
                }

                public BigDecimal getDescuentoAdicional() {
                    return descuentoAdicional;
                }

                public void setDescuentoAdicional(BigDecimal descuentoAdicional) {
                    this.descuentoAdicional = descuentoAdicional;
                }

                public BigDecimal getBaseImponible() {
                    return baseImponible;
                }

                public void setBaseImponible(BigDecimal baseImponible) {
                    this.baseImponible = baseImponible;
                }

                public BigDecimal getTarifa() {
                    return tarifa;
                }

                public void setTarifa(BigDecimal tarifa) {
                    this.tarifa = tarifa;
                }

                public BigDecimal getValor() {
                    return valor;
                }

                public void setValor(BigDecimal valor) {
                    this.valor = valor;
                }
            }
        }

        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {"pago"})
        public static class Pagos {
            @XmlElement(required = true)
            protected List<DetallePago> pago;

            public List<DetallePago> getPago() {
                if (pago == null) {
                    pago = new ArrayList<>();
                }
                return pago;
            }

            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {"formaPago", "total", "plazo", "unidadTiempo"})
            public static class DetallePago {
                @XmlElement(required = true)
                protected String formaPago;
                @XmlElement(required = true)
                protected BigDecimal total;
                protected String plazo;
                protected String unidadTiempo;

                public String getFormaPago() {
                    return formaPago;
                }

                public void setFormaPago(String formaPago) {
                    this.formaPago = formaPago;
                }

                public BigDecimal getTotal() {
                    return total;
                }

                public void setTotal(BigDecimal total) {
                    this.total = total;
                }

                public String getPlazo() {
                    return plazo;
                }

                public void setPlazo(String plazo) {
                    this.plazo = plazo;
                }

                public String getUnidadTiempo() {
                    return unidadTiempo;
                }

                public void setUnidadTiempo(String unidadTiempo) {
                    this.unidadTiempo = unidadTiempo;
                }
            }
        }
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {"detalle"})
    public static class Detalles {
        @XmlElement(required = true)
        protected List<Detalle> detalle;

        public List<Detalle> getDetalle() {
            if (detalle == null) {
                detalle = new ArrayList<>();
            }
            return detalle;
        }

        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "codigoPrincipal", "codigoAuxiliar", "descripcion", "unidadMedida", "cantidad", "precioUnitario",
                "precioSinSubsidio", "descuento", "precioTotalSinImpuesto", "detallesAdicionales", "impuestos"
        })
        public static class Detalle {
            protected String codigoPrincipal;
            protected String codigoAuxiliar;
            @XmlElement(required = true)
            protected String descripcion;
            protected String unidadMedida;
            @XmlElement(required = true)
            protected BigDecimal cantidad;
            @XmlElement(required = true)
            protected BigDecimal precioUnitario;
            protected BigDecimal precioSinSubsidio;
            @XmlElement(required = true)
            protected BigDecimal descuento;
            @XmlElement(required = true)
            protected BigDecimal precioTotalSinImpuesto;
            protected DetallesAdicionales detallesAdicionales;
            @XmlElement(required = true)
            protected Impuestos impuestos;

            public String getCodigoPrincipal() {
                return codigoPrincipal;
            }

            public void setCodigoPrincipal(String codigoPrincipal) {
                this.codigoPrincipal = codigoPrincipal;
            }

            public String getCodigoAuxiliar() {
                return codigoAuxiliar;
            }

            public void setCodigoAuxiliar(String codigoAuxiliar) {
                this.codigoAuxiliar = codigoAuxiliar;
            }

            public String getDescripcion() {
                return descripcion;
            }

            public void setDescripcion(String descripcion) {
                this.descripcion = descripcion;
            }

            public String getUnidadMedida() {
                return unidadMedida;
            }

            public void setUnidadMedida(String unidadMedida) {
                this.unidadMedida = unidadMedida;
            }

            public BigDecimal getCantidad() {
                return cantidad;
            }

            public void setCantidad(BigDecimal cantidad) {
                this.cantidad = cantidad;
            }

            public BigDecimal getPrecioUnitario() {
                return precioUnitario;
            }

            public void setPrecioUnitario(BigDecimal precioUnitario) {
                this.precioUnitario = precioUnitario;
            }

            public BigDecimal getPrecioSinSubsidio() {
                return precioSinSubsidio;
            }

            public void setPrecioSinSubsidio(BigDecimal precioSinSubsidio) {
                this.precioSinSubsidio = precioSinSubsidio;
            }

            public BigDecimal getDescuento() {
                return descuento;
            }

            public void setDescuento(BigDecimal descuento) {
                this.descuento = descuento;
            }

            public BigDecimal getPrecioTotalSinImpuesto() {
                return precioTotalSinImpuesto;
            }

            public void setPrecioTotalSinImpuesto(BigDecimal precioTotalSinImpuesto) {
                this.precioTotalSinImpuesto = precioTotalSinImpuesto;
            }

            public DetallesAdicionales getDetallesAdicionales() {
                return detallesAdicionales;
            }

            public void setDetallesAdicionales(DetallesAdicionales detallesAdicionales) {
                this.detallesAdicionales = detallesAdicionales;
            }

            public Impuestos getImpuestos() {
                return impuestos;
            }

            public void setImpuestos(Impuestos impuestos) {
                this.impuestos = impuestos;
            }

            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {"impuesto"})
            public static class Impuestos {
                @XmlElement(required = true)
                protected List<Impuesto> impuesto;

                public List<Impuesto> getImpuesto() {
                    if (impuesto == null) {
                        impuesto = new ArrayList<>();
                    }
                    return impuesto;
                }
            }

            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {"detAdicional"})
            public static class DetallesAdicionales {
                @XmlElement(required = true)
                protected List<DetAdicional> detAdicional;

                public List<DetAdicional> getDetAdicional() {
                    if (detAdicional == null) {
                        detAdicional = new ArrayList<>();
                    }
                    return detAdicional;
                }

                @XmlAccessorType(XmlAccessType.FIELD)
                @XmlType(name = "")
                public static class DetAdicional {
                    @XmlAttribute
                    protected String nombre;
                    @XmlAttribute
                    protected String valor;

                    public String getNombre() {
                        return nombre;
                    }

                    public void setNombre(String nombre) {
                        this.nombre = nombre;
                    }

                    public String getValor() {
                        return valor;
                    }

                    public void setValor(String valor) {
                        this.valor = valor;
                    }
                }
            }
        }
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {"campoAdicional"})
    public static class InfoAdicional {
        @XmlElement(required = true)
        protected List<CampoAdicional> campoAdicional;

        public List<CampoAdicional> getCampoAdicional() {
            if (campoAdicional == null) {
                campoAdicional = new ArrayList<>();
            }
            return campoAdicional;
        }

        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {"value"})
        public static class CampoAdicional {
            @XmlValue
            protected String value;
            @XmlAttribute
            protected String nombre;

            public String getValue() {
                return value;
            }

            public void setValue(String value) {
                this.value = value;
            }

            public String getNombre() {
                return nombre;
            }

            public void setNombre(String nombre) {
                this.nombre = nombre;
            }
        }
    }
}
