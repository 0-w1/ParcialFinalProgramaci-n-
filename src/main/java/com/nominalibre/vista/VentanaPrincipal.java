package com.nominalibre.vista;

import com.nominalibre.modelo.*;
import com.nominalibre.persistencia.*;
import com.nominalibre.patron.*;
import com.nominalibre.excepciones.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;

public class VentanaPrincipal extends JFrame {
    private final TrabajadorDAO trabajadorDAO=new TrabajadorDAO();
    private final PagoDAO pagoDAO=new PagoDAO();
    private final Liquidador liquidador=new Liquidador();
    private final ContabilidadObserver contabilidad=new ContabilidadObserver();
    private final AlertaObserver alerta=new AlertaObserver();
    private final DefaultTableModel modeloTrab=new DefaultTableModel(new String[]{"Documento","Nombre","Tipo","Fecha ingreso","Detalle","Pago base"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final DefaultTableModel modeloPagos=new DefaultTableModel(new String[]{"ID","Documento","Nombre","Tipo","Mes","Pago","Bono","Total"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable tablaTrab=new JTable(modeloTrab), tablaPagos=new JTable(modeloPagos);
    private final JTextField doc=new JTextField(), nombre=new JTextField(), ingreso=new JTextField("2020-01-01"), valor1=new JTextField(), horas=new JTextField("160"), valorHora=new JTextField("10000"), mes=new JTextField("2026-11"), fechaLiq=new JTextField("2026-11-30");
    private final JComboBox<String> tipo=new JComboBox<>(new String[]{"PLANTA","CONTRATISTA","POR HORAS"});
    private final JCheckBox activarAlerta=new JCheckBox("Activar alerta de pagos mayores a $8.000.000",true);
    private final JLabel estado=new JLabel("Listo.");
    public VentanaPrincipal(){
        super("NóminaLibre — Gestión de nómina");setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1100,700);setLocationRelativeTo(null);
        liquidador.agregarObservador(contabilidad);liquidador.agregarObservador(alerta);
        tipo.addActionListener(e->actualizarCampos());
        activarAlerta.addActionListener(e->alerta.setActivo(activarAlerta.isSelected()));
        JTabbedPane tabs=new JTabbedPane();tabs.addTab("Trabajadores",panelTrabajadores());tabs.addTab("Pagos y consultas",panelPagos());
        add(tabs,BorderLayout.CENTER);add(estado,BorderLayout.SOUTH);actualizarCampos();refrescarTrabajadores();refrescarPagos();
    }
    private JPanel panelTrabajadores(){
        JPanel p=new JPanel(new BorderLayout(8,8));p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JPanel form=new JPanel(new GridLayout(0,4,6,6));
        form.add(new JLabel("Tipo"));form.add(tipo);form.add(new JLabel("Documento (6-10 dígitos)"));form.add(doc);
        form.add(new JLabel("Nombre"));form.add(nombre);form.add(new JLabel("Fecha ingreso (AAAA-MM-DD)"));form.add(ingreso);
        form.add(new JLabel("Salario / contrato"));form.add(valor1);form.add(new JLabel("Horas (solo por horas)"));form.add(horas);
        form.add(new JLabel("Valor hora (solo por horas)"));form.add(valorHora);
        JButton guardar=new JButton("Guardar trabajador"), editar=new JButton("Actualizar seleccionado"), eliminar=new JButton("Eliminar seleccionado"), limpiar=new JButton("Limpiar");
        guardar.addActionListener(e->guardar(false));editar.addActionListener(e->guardar(true));eliminar.addActionListener(e->eliminar());limpiar.addActionListener(e->limpiar());
        JPanel botones=new JPanel(new FlowLayout(FlowLayout.LEFT));for(JButton b:new JButton[]{guardar,editar,eliminar,limpiar})botones.add(b);
        tablaTrab.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaTrab.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&tablaTrab.getSelectedRow()>=0)cargarSeleccion();});
        JPanel arriba=new JPanel(new BorderLayout());arriba.add(form,BorderLayout.CENTER);arriba.add(botones,BorderLayout.SOUTH);
        p.add(arriba,BorderLayout.NORTH);p.add(new JScrollPane(tablaTrab),BorderLayout.CENTER);return p;
    }
    private JPanel panelPagos(){
        JPanel p=new JPanel(new BorderLayout(8,8));p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Mes (AAAA-MM):"));top.add(mes);top.add(new JLabel("Fecha liquidación:"));top.add(fechaLiq);
        JButton liquidar=new JButton("Liquidar todos los trabajadores");JButton consultar=new JButton("Consultar nómina por tipo");JButton faltantes=new JButton("Trabajadores sin liquidar");
        liquidar.addActionListener(e->liquidarTodos());consultar.addActionListener(e->consultaTotales());faltantes.addActionListener(e->consultaFaltantes());
        top.add(liquidar);top.add(consultar);top.add(faltantes);top.add(activarAlerta);
        p.add(top,BorderLayout.NORTH);p.add(new JScrollPane(tablaPagos),BorderLayout.CENTER);
        JLabel pie=new JLabel("Acumulado de contabilidad en esta sesión: "+moneda(contabilidad.getAcumuladoSesion()));
        JButton actualizar=new JButton("Actualizar tabla");actualizar.addActionListener(e->{refrescarPagos();pie.setText("Acumulado de contabilidad en esta sesión: "+moneda(contabilidad.getAcumuladoSesion()));});
        JPanel sur=new JPanel(new BorderLayout());sur.add(pie,BorderLayout.CENTER);sur.add(actualizar,BorderLayout.EAST);p.add(sur,BorderLayout.SOUTH);return p;
    }
    private void actualizarCampos(){String t=(String)tipo.getSelectedItem();valor1.setEnabled(!"POR HORAS".equals(t));horas.setEnabled("POR HORAS".equals(t));valorHora.setEnabled("POR HORAS".equals(t));valor1.setToolTipText("Para planta: salario base. Para contratista: valor mensual del contrato.");}
    private Trabajador crear() throws Exception{
        String d=doc.getText().trim(), n=nombre.getText().trim();LocalDate f=LocalDate.parse(ingreso.getText().trim());
        if(!d.matches("\\d{6,10}"))throw new DocumentoInvalidoException("El documento debe tener entre 6 y 10 dígitos.");
        if(n.isBlank())throw new IllegalArgumentException("Ingrese el nombre.");
        return switch((String)tipo.getSelectedItem()){
            case "PLANTA"->new EmpleadoPlanta(d,n,f,Double.parseDouble(valor1.getText().trim()));
            case "CONTRATISTA"->new Contratista(d,n,f,Double.parseDouble(valor1.getText().trim()));
            default->new EmpleadoPorHoras(d,n,f,Integer.parseInt(horas.getText().trim()),Double.parseDouble(valorHora.getText().trim()));
        };
    }
    private void guardar(boolean actualizar){
        try{
            Trabajador t=crear();
            if(actualizar){if(!trabajadorDAO.existe(t.getDocumento()))throw new Exception("Seleccione un trabajador existente y conserve su documento.");trabajadorDAO.actualizar(t);}
            else trabajadorDAO.guardar(t);
            refrescarTrabajadores();limpiar();estado.setText("Trabajador guardado correctamente.");
        }catch(Exception ex){mensaje(ex.getMessage());}
    }
    private void eliminar(){
        int r=tablaTrab.getSelectedRow();if(r<0){mensaje("Seleccione un trabajador.");return;}
        String d=String.valueOf(modeloTrab.getValueAt(r,0));
        if(JOptionPane.showConfirmDialog(this,"¿Eliminar el trabajador "+d+"?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            try{trabajadorDAO.eliminar(d);refrescarTrabajadores();refrescarPagos();limpiar();}catch(Exception ex){mensaje(ex.getMessage());}
    }
    private void cargarSeleccion(){
        int r=tablaTrab.getSelectedRow();doc.setText(String.valueOf(modeloTrab.getValueAt(r,0)));nombre.setText(String.valueOf(modeloTrab.getValueAt(r,1)));
        tipo.setSelectedItem(String.valueOf(modeloTrab.getValueAt(r,2)));ingreso.setText(String.valueOf(modeloTrab.getValueAt(r,3)));
        try{for(Trabajador t:trabajadorDAO.listar())if(t.getDocumento().equals(doc.getText())){
            if(t instanceof EmpleadoPlanta)valor1.setText(String.valueOf(((EmpleadoPlanta)t).getSalarioBase()));
            if(t instanceof Contratista)valor1.setText(String.valueOf(((Contratista)t).getValorContrato()));
            if(t instanceof EmpleadoPorHoras){horas.setText(String.valueOf(((EmpleadoPorHoras)t).getHoras()));valorHora.setText(String.valueOf(((EmpleadoPorHoras)t).getValorHora()));}
        }}catch(Exception ex){mensaje(ex.getMessage());}
    }
    private void limpiar(){doc.setText("");nombre.setText("");valor1.setText("");horas.setText("160");valorHora.setText("10000");tablaTrab.clearSelection();}
    private void refrescarTrabajadores(){
        try{modeloTrab.setRowCount(0);for(Trabajador t:trabajadorDAO.listar())modeloTrab.addRow(new Object[]{t.getDocumento(),t.getNombre(),t.getTipo(),t.getFechaIngreso(),t.getDetalle(),moneda(t.calcularPago())});}
        catch(Exception ex){mensaje("Error consultando trabajadores: "+ex.getMessage());}
    }
    private void refrescarPagos(){
        try{modeloPagos.setRowCount(0);for(Object[] o:pagoDAO.listar())modeloPagos.addRow(o);}
        catch(Exception ex){mensaje("Error consultando pagos: "+ex.getMessage());}
    }
    private void liquidarTodos(){
        try{
            String m=mes.getText().trim();if(!m.matches("\\d{4}-\\d{2}"))throw new IllegalArgumentException("El mes debe tener formato AAAA-MM.");
            LocalDate f=LocalDate.parse(fechaLiq.getText().trim());if(!f.toString().startsWith(m))throw new IllegalArgumentException("La fecha de liquidación debe pertenecer al mes indicado.");
            int ok=0;for(Trabajador t:trabajadorDAO.listar()){
                try{Pago pago=liquidador.liquidar(t,m,f);pagoDAO.guardar(pago);ok++;}
                catch(java.sql.SQLException ex){if(ex.getMessage()!=null&&ex.getMessage().contains("UNIQUE"))continue;throw ex;}
            }
            refrescarPagos();mensaje("Liquidaciones guardadas: "+ok+". "+moneda(contabilidad.getAcumuladoSesion())+" acumulados en esta sesión.");
        }catch(Exception ex){mensaje(ex.getMessage());}
    }
    private void consultaTotales(){
        try{Map<String,Double> m=pagoDAO.totalPorTipo(mes.getText().trim());StringBuilder b=new StringBuilder("Nómina de "+mes.getText()+":\\n");
            for(var e:m.entrySet())b.append(e.getKey()).append(": ").append(moneda(e.getValue())).append("\\n");
            JOptionPane.showMessageDialog(this,b.length()>0?b.toString():"No hay pagos para ese mes.");
        }catch(Exception ex){mensaje(ex.getMessage());}
    }
    private void consultaFaltantes(){
        try{var l=pagoDAO.sinLiquidar(mes.getText().trim());JOptionPane.showMessageDialog(this,l.isEmpty()?"Todos tienen pago liquidado.":String.join("\\n",l),"Sin liquidar",JOptionPane.INFORMATION_MESSAGE);}
        catch(Exception ex){mensaje(ex.getMessage());}
    }
    private String moneda(double v){return String.format("$%,.2f",v);}
    private void mensaje(String s){JOptionPane.showMessageDialog(this,s==null?"Error inesperado":s,"NóminaLibre",JOptionPane.INFORMATION_MESSAGE);}
}
