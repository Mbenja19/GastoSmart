/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Gui;

import javax.swing.JCheckBox;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
import Clases.CategoriaNoEliminableException;
import Clases.Categoria;
import Clases.Usuario;
/**
 *
 * @author elizabet
 */
public class PanelCategoria extends javax.swing.JPanel {

    private Usuario usuario;
    private Runnable alCambiar;
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] { "Nombre", "Tipo", "Estado", "Reservado (S/)" }, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    /**
     * Creates new form PanelCategoriaVista
     */
    public PanelCategoria() {
        initComponents();
    }
    
    public PanelCategoria(Usuario usuario, Runnable alCambiar) {
        initComponents();
        this.usuario = usuario;
        this.alCambiar = alCambiar;
        tabla.setModel(modelo);
    }

    public void actualizar() {
        modelo.setRowCount(0);
        for (Categoria c : usuario.getCategorias()) {
            modelo.addRow(new Object[] { c.getNombre(),
                    c.isEsencial() ? "esencial" : "no esencial",
                    c.isActiva() ? "activa" : "inactiva",
                    String.format("%.2f", c.getMontoReservado()) });
        }
    }

        // Devuelve la categoría seleccionada en la tabla, o null (con aviso) si no hay ninguna
    private Categoria categoriaSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Util.error(this, "Primero selecciona una categoría de la tabla.");
            return null;
        }
        return usuario.getCategorias().get(tabla.convertRowIndexToModel(fila));
    }

    // El monto reservado no puede ser mayor al dinero libre
    private Double leerReserva(String texto) {
        Double monto = Util.leerMonto(this, texto, "Monto reservado", true);
        if (monto == null) {
            return null;
        }
        double libre = usuario.calcularDineroLibre();
        if (monto > libre) {
            Util.error(this, String.format("No puedes reservar más de tu dinero libre (S/ %.2f).", libre));
            return null;
        }
        return monto;
    }

    private void agregar() {
        JTextField txtNombre = new JTextField(15);
        JCheckBox chkEsencial = new JCheckBox("Es una necesidad (esencial)");
        JTextField txtReservado = new JTextField("0", 10);
        Double[] reservado = new Double[1];

        boolean ok = Util.pedirDatos(this, "Agregar categoría",
                new Object[] { "Nombre de la categoría:", txtNombre, chkEsencial,
                        "Monto que quieres reservar para ella (S/):", txtReservado },
                () -> {
                    String nombre = txtNombre.getText().trim();
                    if (nombre.isEmpty()) {
                        Util.error(this, "El nombre no puede estar vacío.");
                        return false;
                    }
                    for (Categoria c : usuario.getCategorias()) {
                        if (c.getNombre().equalsIgnoreCase(nombre)) {
                            Util.error(this, "Esa categoría ya existe.");
                            return false;
                        }
                    }
                    reservado[0] = leerReserva(txtReservado.getText());
                    return reservado[0] != null;
                });
        if (!ok) {
            return;
        }
        usuario.agregarCategoria(new Categoria(txtNombre.getText().trim(), chkEsencial.isSelected(), reservado[0]));
        alCambiar.run();
    }

    private void cambiarEstado() {
        Categoria c = categoriaSeleccionada();
        if (c == null) {
            return;
        }
        if (c.isActiva()) {
            c.desactivar();
        } else {
            c.activar();
            // Si ya no tiene reserva, se ofrece reservar un monto nuevo
            if (c.getMontoReservado() == 0) {
                int r = JOptionPane.showConfirmDialog(this,
                        "¿Quieres reservar un monto nuevo para \"" + c.getNombre() + "\"?",
                        "Reactivar categoría", JOptionPane.YES_NO_OPTION);
                if (r == JOptionPane.YES_OPTION) {
                    JTextField txt = new JTextField("0", 10);
                    Double[] monto = new Double[1];
                    boolean ok = Util.pedirDatos(this, "Reservar monto",
                            new Object[] { "Monto a reservar (S/):", txt },
                            () -> {
                                monto[0] = leerReserva(txt.getText());
                                return monto[0] != null;
                            });
                    if (ok) {
                        c.setMontoReservado(monto[0]);
                    }
                }
            }
        }
        alCambiar.run();
    }

    private void editar() {
        Categoria c = categoriaSeleccionada();
        if (c == null) {
            return;
        }
        JCheckBox chkEsencial = new JCheckBox("Debe ser una necesidad (esencial)", c.isEsencial());
        boolean ok = Util.pedirDatos(this, "Editar \"" + c.getNombre() + "\"",
                new Object[] { chkEsencial }, () -> true);
        if (!ok) {
            return;
        }
        c.setEsencial(chkEsencial.isSelected());
        alCambiar.run();
    }

    private void eliminar() {
        Categoria c = categoriaSeleccionada();
        if (c == null) {
            return;
        }
        if (!c.isActiva()) {
            int r = JOptionPane.showConfirmDialog(this,
                    "¿Seguro que quieres eliminar \"" + c.getNombre() + "\"?",
                    "Eliminar categoría", JOptionPane.YES_NO_OPTION);
            if (r != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try {
            usuario.eliminarCategoria(c);
            alCambiar.run();
        } catch (CategoriaNoEliminableException e) {
            Util.aviso(this, e.getMessage());
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnEstado = new javax.swing.JButton();
        btnAgregar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabla = new javax.swing.JTable();
        btnEditar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setMinimumSize(new java.awt.Dimension(790, 440));
        setPreferredSize(new java.awt.Dimension(790, 440));

        btnEstado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnEstado.setText("Activar / desactivar categoría seleccionada");
        btnEstado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEstadoActionPerformed(evt);
            }
        });

        btnAgregar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnAgregar.setText("Agregar categoría");
        btnAgregar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarActionPerformed(evt);
            }
        });

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tabla.setShowHorizontalLines(true);
        tabla.setShowVerticalLines(true);
        jScrollPane1.setViewportView(tabla);

        btnEditar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnEditar.setText("Editar Tipo");
        btnEditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarActionPerformed(evt);
            }
        });

        btnEliminar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 750, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAgregar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEstado)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEditar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEliminar)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAgregar)
                    .addComponent(btnEstado)
                    .addComponent(btnEditar)
                    .addComponent(btnEliminar))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 355, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        agregar();
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEstadoActionPerformed
        cambiarEstado();
    }//GEN-LAST:event_btnEstadoActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminar();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        editar();
    }//GEN-LAST:event_btnEditarActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnEstado;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tabla;
    // End of variables declaration//GEN-END:variables
}
