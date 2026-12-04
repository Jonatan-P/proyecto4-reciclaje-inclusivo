package pe.edu.utp.reciclaje.vista;

import java.awt.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import pe.edu.utp.reciclaje.controlador.RBGestionControlador;
import pe.edu.utp.reciclaje.modelo.RBGestion.*;
import pe.edu.utp.reciclaje.modelo.RBRutaBorrador;
import pe.edu.utp.reciclaje.patrones.reporte.*;
import pe.edu.utp.reciclaje.servicio.RBGestionFacade;

/** Presentación de los módulos adicionales. El SQL permanece en el DAO. */
public final class RBModulosPanel {
    private final JFrame ventana;
    private final JTabbedPane tabs;
    private final RBGestionControlador c=new RBGestionControlador();
    private final JTextField dni=campo(), nombre=campo(), direccion=campo(), distrito=campo(), estimado=campo();
    private final JComboBox<String> material=new JComboBox<>(RBGestionFacade.MATERIALES.toArray(String[]::new));
    private final JComboBox<RecicladorOpcion> reciclador=new JComboBox<>();
    private final DefaultTableModel solicitudes=tabla("ID","DNI ciudadano","Ciudadano","Dirección","Distrito","Material","Kg est.","Estado","Reciclador");
    private final JTable tSolicitudes=new JTable(solicitudes);
    private record OpcionSolicitud(int id,String nombre) { @Override public String toString(){return id+" - "+nombre;} }
    private final JComboBox<OpcionSolicitud> solicitudRuta=new JComboBox<>();
    private final JTextField descripcion=campo(), fecha=new JTextField(LocalDate.now().toString()), real=campo();
    private final DefaultTableModel rutas=tabla("ID ruta","Solicitud","Descripción","Fecha","Estado","Kg reales","Dirección","Reciclador");
    private final JTable tRutas=new JTable(rutas);
    private final JTextField puntos=campo();
    private final DefaultTableModel saldos=tabla("DNI","Ciudadano","Saldo puntos"), movimientos=tabla("DNI","Concepto","Puntos","Fecha");
    private final JTable tSaldos=new JTable(saldos), tMovimientos=new JTable(movimientos);
    private final JTextArea resumen=new JTextArea(3,40);
    private final DefaultTableModel porMaterial=tabla("Material","Recojos","Kg recuperados"), porDistrito=tabla("Distrito","Recojos","Kg recuperados");
    private final JPanel pSolicitudes,pRutas,pIncentivos,pReportes;
    @FunctionalInterface private interface Accion{void ejecutar() throws Exception;}
    public RBModulosPanel(JFrame ventana,JTabbedPane tabs){
        this.ventana=ventana;this.tabs=tabs;
        pSolicitudes=solicitudesPanel();pRutas=rutasPanel();pIncentivos=incentivosPanel();pReportes=reportesPanel();
        tabs.addTab("2 Solicitudes",pSolicitudes);tabs.addTab("3 Rutas",pRutas);
        tabs.addTab("4 Incentivos",pIncentivos);tabs.addTab("5 Reportes",pReportes);
        tabs.addChangeListener(e->refrescarActual());
        c.suscribir(()->SwingUtilities.invokeLater(this::refrescarActual));
    }
    private static JTextField campo(){return new JTextField();}
    private static DefaultTableModel tabla(String... cols){
        return new DefaultTableModel(cols,0){@Override public boolean isCellEditable(int row,int col){return false;}};
    }
    private static JPanel contenedor(){JPanel p=new JPanel(new BorderLayout(8,8));p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));return p;}
    private static JPanel formulario(String titulo){JPanel p=new JPanel(new GridLayout(0,4,8,8));p.setBorder(BorderFactory.createTitledBorder(titulo));return p;}
    private static void campo(JPanel p,String nombre,JComponent c){p.add(new JLabel(nombre));p.add(c);}
    private JButton boton(String texto,Accion a){
        JButton b=new JButton(texto);b.addActionListener(e->seguro(a));return b;
    }
    private void seguro(Accion a){
        try{a.ejecutar();}catch(Exception ex){JOptionPane.showMessageDialog(ventana,"No se pudo completar la operación:\n"+ex.getMessage(),"Aviso",JOptionPane.ERROR_MESSAGE);}
    }
    private void ok(String m){JOptionPane.showMessageDialog(ventana,m,"Operación completada",JOptionPane.INFORMATION_MESSAGE);}
    private boolean confirmar(String m){return JOptionPane.showConfirmDialog(ventana,m,"Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;}
    private static JScrollPane scroll(JTable t){t.setRowHeight(24);t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);t.setAutoCreateRowSorter(true);return new JScrollPane(t);}
    private static int seleccionado(JTable t){
        int f=t.getSelectedRow();if(f<0)throw new IllegalArgumentException("Seleccione una fila de la tabla");
        return t.convertRowIndexToModel(f);
    }
    private int id(JTable t){return ((Number)t.getModel().getValueAt(seleccionado(t),0)).intValue();}
    private String txt(JTextField c){return c.getText().trim();}
    private BigDecimal kg(JTextField c){
        try{return new BigDecimal(txt(c).replace(',','.'));}catch(NumberFormatException ex){throw new IllegalArgumentException("Ingrese un peso numérico válido");}
    }
    private LocalDate fechaPlan(){try{return LocalDate.parse(txt(fecha));}catch(Exception ex){throw new IllegalArgumentException("Use fecha AAAA-MM-DD");}}
    private void refrescarActual(){
        Component p=tabs.getSelectedComponent();
        if(p==pSolicitudes)seguro(this::cargarSolicitudes);
        else if(p==pRutas)seguro(this::cargarRutas);
        else if(p==pIncentivos)seguro(this::cargarIncentivos);
        else if(p==pReportes)seguro(()->cargarReporte(true));
    }
    private JPanel solicitudesPanel(){
        JPanel p=contenedor(),f=formulario("Nueva solicitud ciudadana");
        campo(f,"DNI ciudadano (8 dígitos)",dni);campo(f,"Nombre",nombre);
        campo(f,"Dirección de recojo",direccion);campo(f,"Distrito",distrito);
        campo(f,"Material",material);campo(f,"Kg estimados",estimado);
        JPanel acciones=new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(boton("Registrar solicitud",()->{
            c.solicitar(txt(dni),txt(nombre),txt(direccion),txt(distrito),(String)material.getSelectedItem(),kg(estimado));
            dni.setText("");nombre.setText("");direccion.setText("");distrito.setText("");estimado.setText("");ok("Solicitud registrada.");
        }));
        acciones.add(new JLabel("Reciclador activo:"));reciclador.setPreferredSize(new Dimension(200,28));acciones.add(reciclador);
        acciones.add(boton("Asignar selección",()->{
            RecicladorOpcion r=(RecicladorOpcion)reciclador.getSelectedItem();if(r==null)throw new IllegalArgumentException("Registre un reciclador activo primero");
            c.asignar(id(tSolicitudes),r.id());ok("Reciclador asignado. Continúe en Rutas.");
        }));
        acciones.add(boton("Cancelar",()->{int id=id(tSolicitudes);if(confirmar("¿Cancelar solicitud "+id+"?")){c.cancelar(id);ok("Solicitud cancelada.");}}));
        acciones.add(boton("Actualizar lista",this::cargarSolicitudes));
        JPanel arriba=new JPanel(new BorderLayout());arriba.add(f,BorderLayout.CENTER);arriba.add(acciones,BorderLayout.SOUTH);
        p.add(arriba,BorderLayout.NORTH);p.add(scroll(tSolicitudes),BorderLayout.CENTER);
        p.add(new JLabel("Seleccione una solicitud PENDIENTE para asignarla. Los datos de prueba deben ser ficticios."),BorderLayout.SOUTH);return p;
    }
    private void cargarSolicitudes()throws Exception{
        List<Solicitud> datos=c.solicitudes();List<RecicladorOpcion> activos=c.recicladores();
        solicitudes.setRowCount(0);
        for(Solicitud s:datos)solicitudes.addRow(new Object[]{s.id(),s.dni(),s.ciudadano(),s.direccion(),s.distrito(),s.material(),s.kg(),s.estado(),s.reciclador()});
        reciclador.removeAllItems();for(RecicladorOpcion r:activos)reciclador.addItem(r);
    }
    private JPanel rutasPanel(){
        JPanel p=contenedor(),f=formulario("Planificar y seguir el recojo");
        campo(f,"Solicitud asignada",solicitudRuta);campo(f,"Descripción del recorrido",descripcion);
        campo(f,"Fecha (AAAA-MM-DD)",fecha);campo(f,"Kg reales al terminar",real);
        JPanel acciones=new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(boton("Planificar ruta",()->{
            OpcionSolicitud s=(OpcionSolicitud)solicitudRuta.getSelectedItem();if(s==null)throw new IllegalArgumentException("Asigne antes una solicitud sin ruta");
            c.planificar(s.id(),new RBRutaBorrador(txt(descripcion),fechaPlan()));descripcion.setText("");ok("Ruta planificada.");
        }));
        acciones.add(boton("Copiar planificación",()->{
            int x=seleccionado(tRutas);
            RBRutaBorrador b=new RBRutaBorrador(rutas.getValueAt(x,2).toString(),LocalDate.parse(rutas.getValueAt(x,3).toString())).copiar();
            descripcion.setText(b.descripcion());fecha.setText(b.fecha().toString());
            ok("Borrador copiado. Seleccione otra solicitud y pulse Planificar ruta.");
        }));
        acciones.add(boton("Iniciar ruta",()->{c.iniciar(id(tRutas));ok("Ruta en recorrido.");}));
        acciones.add(boton("Completar recojo",()->{
            int id=id(tRutas);BigDecimal peso=kg(real);int pto=c.puntos(peso);
            if(confirmar("¿Completar ruta "+id+" con "+peso+" kg y acreditar "+pto+" puntos?")){
                c.completar(id,peso);real.setText("");ok("Recojo completado. Se acreditaron "+pto+" puntos.");
            }
        }));
        acciones.add(boton("Actualizar lista",this::cargarRutas));
        JPanel arriba=new JPanel(new BorderLayout());arriba.add(f,BorderLayout.CENTER);arriba.add(acciones,BorderLayout.SOUTH);
        p.add(arriba,BorderLayout.NORTH);p.add(scroll(tRutas),BorderLayout.CENTER);
        p.add(new JLabel("Seguimiento manual: PLANIFICADA → EN_RUTA → COMPLETADA. Sin geolocalización GPS."),BorderLayout.SOUTH);return p;
    }
    private void cargarRutas()throws Exception{
        List<Ruta> datos=c.rutas();List<Solicitud> ss=c.solicitudes();
        rutas.setRowCount(0);for(Ruta r:datos)rutas.addRow(new Object[]{r.id(),r.solicitud(),r.descripcion(),r.fecha(),r.estado(),r.kg(),r.direccion(),r.reciclador()});
        Set<Integer> usadas=datos.stream().map(Ruta::solicitud).collect(Collectors.toSet());
        solicitudRuta.removeAllItems();
        for(Solicitud s:ss)if("ASIGNADA".equals(s.estado())&&!usadas.contains(s.id()))solicitudRuta.addItem(new OpcionSolicitud(s.id(),s.ciudadano()+" / "+s.distrito()));
    }
    private JPanel incentivosPanel(){
        JPanel p=contenedor();
        JPanel arriba=new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Puntos a canjear:"));puntos.setPreferredSize(new Dimension(100,28));arriba.add(puntos);
        arriba.add(boton("Canjear selección",()->{
            String d=saldos.getValueAt(seleccionado(tSaldos),0).toString();int valor;
            try{valor=Integer.parseInt(txt(puntos));}catch(NumberFormatException e){throw new IllegalArgumentException("Ingrese cantidad entera de puntos");}
            if(confirmar("¿Canjear "+valor+" puntos (simulación académica)?")){c.canjear(d,valor);puntos.setText("");ok("Canje registrado.");}
        }));
        arriba.add(boton("Movimientos del ciudadano",()->cargarMovimientos(saldos.getValueAt(seleccionado(tSaldos),0).toString())));
        arriba.add(boton("Actualizar todo",this::cargarIncentivos));
        JPanel tablas=new JPanel(new GridLayout(2,1,8,8));JPanel a=contenedor(),b=contenedor();
        a.setBorder(BorderFactory.createTitledBorder("Saldo por ciudadano"));a.add(scroll(tSaldos));
        b.setBorder(BorderFactory.createTitledBorder("Historial de puntos y canjes"));b.add(scroll(tMovimientos));
        tablas.add(a);tablas.add(b);p.add(arriba,BorderLayout.NORTH);p.add(tablas,BorderLayout.CENTER);
        p.add(new JLabel("Regla académica: 10 puntos/kg (redondeo hacia abajo, mínimo 1); +20 desde 10 kg. Canje simulado."),BorderLayout.SOUTH);return p;
    }
    private void cargarIncentivos()throws Exception{
        List<Saldo> datos=c.saldos();saldos.setRowCount(0);
        for(Saldo s:datos)saldos.addRow(new Object[]{s.dni(),s.nombre(),s.puntos()});
        cargarMovimientos("");
    }
    private void cargarMovimientos(String d)throws Exception{
        List<Movimiento> datos=c.movimientos(d);movimientos.setRowCount(0);
        for(Movimiento m:datos)movimientos.addRow(new Object[]{m.dni(),m.concepto(),m.puntos(),m.fecha()});
    }
    private JPanel reportesPanel(){
        JPanel p=contenedor(),a=new JPanel(new BorderLayout()),botones=new JPanel(new FlowLayout(FlowLayout.LEFT));
        resumen.setEditable(false);resumen.setLineWrap(true);resumen.setWrapStyleWord(true);resumen.setFont(new Font("Dialog",Font.BOLD,14));
        botones.add(boton("Actualizar reporte",()->cargarReporte(true)));
        botones.add(boton("Exportar CSV",()->{
            Reporte reporte=c.reporte(false);
            JFileChooser chooser=new JFileChooser();chooser.setSelectedFile(new java.io.File("Reporte_Ambiental_RB.csv"));
            if(chooser.showSaveDialog(ventana)==JFileChooser.APPROVE_OPTION){
                Path destino=chooser.getSelectedFile().toPath();
                if(!destino.toString().toLowerCase().endsWith(".csv"))destino=Path.of(destino+".csv");
                if(Files.exists(destino)&&!confirmar("¿Reemplazar el archivo existente?"))return;
                Files.writeString(destino,"\uFEFF"+new RBReporteAmbiental(new RBFormatoCsv()).generar(reporte),StandardCharsets.UTF_8);
                ok("Reporte CSV guardado.");
            }
        }));
        a.add(botones,BorderLayout.NORTH);a.add(resumen,BorderLayout.CENTER);p.add(a,BorderLayout.NORTH);
        JPanel g=new JPanel(new GridLayout(1,2,8,8)),m=contenedor(),d=contenedor();
        m.setBorder(BorderFactory.createTitledBorder("Por material"));m.add(scroll(new JTable(porMaterial)));
        d.setBorder(BorderFactory.createTitledBorder("Por distrito"));d.add(scroll(new JTable(porDistrito)));
        g.add(m);g.add(d);p.add(g,BorderLayout.CENTER);
        p.add(new JLabel("Los kilos corresponden solo a rutas completadas. No se estiman emisiones de CO₂."),BorderLayout.SOUTH);return p;
    }
    private void cargarReporte(boolean actualizar)throws Exception{
        Reporte d=c.reporte(actualizar);resumen.setText(new RBReporteAmbiental(new RBFormatoTexto()).generar(d));
        porMaterial.setRowCount(0);for(Grupo g:d.materiales())porMaterial.addRow(new Object[]{g.nombre(),g.cantidad(),g.kg()});
        porDistrito.setRowCount(0);for(Grupo g:d.distritos())porDistrito.addRow(new Object[]{g.nombre(),g.cantidad(),g.kg()});
    }
}
