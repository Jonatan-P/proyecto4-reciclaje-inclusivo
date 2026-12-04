package pe.edu.utp.reciclaje.vista;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import pe.edu.utp.reciclaje.controlador.RBRecicladorControlador;
import pe.edu.utp.reciclaje.modelo.RBReciclador;

public class RBVentanaPrincipal extends JFrame {
    private final RBRecicladorControlador rbControlador=new RBRecicladorControlador();
    private final JTextField rbTxtDni=new JTextField(), rbTxtNombres=new JTextField(), rbTxtApellidos=new JTextField(),
        rbTxtTelefono=new JTextField(), rbTxtDireccion=new JTextField(), rbTxtDistrito=new JTextField(), rbTxtCorreo=new JTextField(), rbTxtBuscar=new JTextField();
    private final JCheckBox rbChkActivo=new JCheckBox("Activo",true);
    private final DefaultTableModel rbModeloTabla=new DefaultTableModel(new String[]{"ID","DNI","Nombres","Apellidos","Teléfono","Dirección","Distrito","Correo","Activo"},0){
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable rbTabla=new JTable(rbModeloTabla);

    public RBVentanaPrincipal(){
        setTitle("Proyecto 4 – Reciclaje inclusivo | Cinco módulos");
        setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(1280,720); setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));
        JLabel titulo=new JLabel("PLATAFORMA DE GESTIÓN DE RESIDUOS SÓLIDOS Y RECICLAJE INCLUSIVO",SwingConstants.CENTER);
        titulo.setFont(new Font("Arial",Font.BOLD,18)); titulo.setBorder(BorderFactory.createEmptyBorder(15,8,8,8)); add(titulo,BorderLayout.NORTH);
        JPanel centro=new JPanel(new BorderLayout(8,8)); centro.setBorder(BorderFactory.createEmptyBorder(5,12,12,12));
        JPanel formulario=new JPanel(new GridLayout(0,4,8,8)); formulario.setBorder(BorderFactory.createTitledBorder("Datos del reciclador"));
        agregar(formulario,"DNI (8 dígitos)",rbTxtDni); agregar(formulario,"Nombres",rbTxtNombres);
        agregar(formulario,"Apellidos",rbTxtApellidos); agregar(formulario,"Teléfono",rbTxtTelefono);
        agregar(formulario,"Dirección",rbTxtDireccion); agregar(formulario,"Distrito",rbTxtDistrito);
        agregar(formulario,"Correo",rbTxtCorreo); formulario.add(new JLabel("Estado")); formulario.add(rbChkActivo);
        JPanel acciones=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton rbBtnNuevo=new JButton("Limpiar"), rbBtnRegistrar=new JButton("Registrar"), rbBtnActualizar=new JButton("Actualizar"), rbBtnEliminar=new JButton("Eliminar"), rbBtnBuscar=new JButton("Buscar"), rbBtnListar=new JButton("Listar todo");
        acciones.add(rbBtnNuevo); acciones.add(rbBtnRegistrar); acciones.add(rbBtnActualizar); acciones.add(rbBtnEliminar);
        acciones.add(new JLabel("Buscar:")); rbTxtBuscar.setPreferredSize(new Dimension(160,28)); acciones.add(rbTxtBuscar); acciones.add(rbBtnBuscar); acciones.add(rbBtnListar);
        JPanel superior=new JPanel(new BorderLayout(5,5)); superior.add(formulario,BorderLayout.CENTER); superior.add(acciones,BorderLayout.SOUTH);
        centro.add(superior,BorderLayout.NORTH); rbTabla.setRowHeight(24); centro.add(new JScrollPane(rbTabla),BorderLayout.CENTER); JTabbedPane pestañas=new JTabbedPane(); pestañas.addTab("1 Recicladores",centro); add(pestañas,BorderLayout.CENTER); new RBModulosPanel(this,pestañas);
        rbBtnNuevo.addActionListener(e->limpiar()); rbBtnRegistrar.addActionListener(e->registrar());
        rbBtnActualizar.addActionListener(e->actualizar()); rbBtnEliminar.addActionListener(e->eliminar());
        rbBtnBuscar.addActionListener(e->cargar(rbTxtBuscar.getText())); rbBtnListar.addActionListener(e->cargar(""));
        rbTabla.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&rbTabla.getSelectedRow()>=0) seleccionar();});
        cargar("");
    }
    private void agregar(JPanel p,String etiqueta,JTextField campo){p.add(new JLabel(etiqueta));p.add(campo);}
    private void registrar(){
        try{rbControlador.registrar(rbTxtDni.getText().trim(),rbTxtNombres.getText().trim(),rbTxtApellidos.getText().trim(),rbTxtTelefono.getText().trim(),rbTxtDireccion.getText().trim(),rbTxtDistrito.getText().trim(),rbTxtCorreo.getText().trim());
            JOptionPane.showMessageDialog(this,"Reciclador registrado correctamente."); limpiar(); cargar("");}
        catch(Exception ex){error(ex);}
    }
    private void actualizar(){
        int fila=rbTabla.getSelectedRow(); if(fila<0){aviso("Seleccione un reciclador.");return;}
        try{rbControlador.actualizar((int)rbModeloTabla.getValueAt(fila,0),rbTxtDni.getText().trim(),rbTxtNombres.getText().trim(),rbTxtApellidos.getText().trim(),rbTxtTelefono.getText().trim(),rbTxtDireccion.getText().trim(),rbTxtDistrito.getText().trim(),rbTxtCorreo.getText().trim(),rbChkActivo.isSelected());
            JOptionPane.showMessageDialog(this,"Datos actualizados."); limpiar(); cargar("");}
        catch(Exception ex){error(ex);}
    }
    private void eliminar(){
        int fila=rbTabla.getSelectedRow(); if(fila<0){aviso("Seleccione un reciclador.");return;}
        if(JOptionPane.showConfirmDialog(this,"¿Eliminar el registro seleccionado?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            try{rbControlador.eliminar((int)rbModeloTabla.getValueAt(fila,0)); JOptionPane.showMessageDialog(this,"Registro eliminado."); limpiar(); cargar("");}
            catch(Exception ex){error(ex);}
        }
    }
    private void cargar(String filtro){
        try{rbModeloTabla.setRowCount(0); List<RBReciclador> lista=rbControlador.listar(filtro);
            for(RBReciclador r:lista) rbModeloTabla.addRow(new Object[]{r.getRbId(),r.getRbDni(),r.getRbNombres(),r.getRbApellidos(),r.getRbTelefono(),r.getRbDireccion(),r.getRbDistrito(),r.getRbCorreo(),r.isRbActivo()?"Sí":"No"});
        }catch(Exception ex){error(ex);}
    }
    private void seleccionar(){
        int f=rbTabla.getSelectedRow(); if(f<0)return;
        rbTxtDni.setText(String.valueOf(rbModeloTabla.getValueAt(f,1))); rbTxtNombres.setText(String.valueOf(rbModeloTabla.getValueAt(f,2)));
        rbTxtApellidos.setText(String.valueOf(rbModeloTabla.getValueAt(f,3))); rbTxtTelefono.setText(java.util.Objects.toString(rbModeloTabla.getValueAt(f,4),""));
        rbTxtDireccion.setText(String.valueOf(rbModeloTabla.getValueAt(f,5))); rbTxtDistrito.setText(String.valueOf(rbModeloTabla.getValueAt(f,6)));
        rbTxtCorreo.setText(java.util.Objects.toString(rbModeloTabla.getValueAt(f,7),"")); rbChkActivo.setSelected("Sí".equals(rbModeloTabla.getValueAt(f,8)));
    }
    private void limpiar(){rbTxtDni.setText("");rbTxtNombres.setText("");rbTxtApellidos.setText("");rbTxtTelefono.setText("");rbTxtDireccion.setText("");rbTxtDistrito.setText("");rbTxtCorreo.setText("");rbChkActivo.setSelected(true);rbTabla.clearSelection();}
    private void aviso(String s){JOptionPane.showMessageDialog(this,s,"Aviso",JOptionPane.WARNING_MESSAGE);}
    private void error(Exception ex){JOptionPane.showMessageDialog(this,"No se pudo completar la operación:\n"+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}
}
