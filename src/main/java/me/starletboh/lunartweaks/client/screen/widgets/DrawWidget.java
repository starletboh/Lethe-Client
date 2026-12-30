package me.starletboh.lunartweaks.client.screen.widgets;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.function.Consumer;

public class DrawWidget extends AbstractWidget {
    private static final int MAX_GRID = 112, GAP = 6;


    private static int brush = 0xFFFFFFFF;

    private final int[][] cells;
    private final int rows, cols, cell;
    private final Consumer<int[][]> onChange;
    private final ColorPickerWidget picker;

    private boolean painting, erasing;
    private int lastCol, lastRow;

    public DrawWidget(Component label, int[][] source, Consumer<int[][]> onChange) {
        super(0, 0, 0, 0, label);
        this.cells = copy(source);
        this.rows = cells.length;
        this.cols = cells[0].length;
        this.cell = Math.max(2, MAX_GRID / Math.max(rows, cols));
        this.onChange = onChange;
        this.picker = new ColorPickerWidget(Component.literal("Brush"), brush, c -> brush = c);

        this.width = Math.max(picker.getWidth(), cols * cell) + picker.getWidth() + 5*GAP;
        this.height = rows * cell + 3*GAP ;
    }

    private static int[][] copy(int[][] source) {
        return Arrays.stream(source).map(int[]::clone).toArray(int[][]::new);
    }

    private void placePicker() {
        picker.setPosition(getX()+ rows * cell + 12*GAP, getY()) ;
    }

    private int colAt(double x) { return (int) Math.floor((x - getX()) / cell); }
    private int rowAt(double y) { return (int) Math.floor((y - getY()) / cell); }

    private boolean inGrid(int col, int row) {
        return col >= 0 && col < cols && row >= 0 && row < rows;
    }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int x = getX() + col * cell, y = getY() + row * cell;
                g.fill(x, y, x + cell, y + cell, (row + col) % 2 == 0 ? 0xFF3A3A3A : 0xFF2A2A2A);
                if (cells[row][col] != 0) g.fill(x, y, x + cell, y + cell, cells[row][col]);
            }
        }

        placePicker();
        picker.extractRenderState(g, mouseX, mouseY, a);
    }

    @Override
    public void onClick(@NonNull MouseButtonEvent event, boolean doubleClick) {
        placePicker();
        painting = false;

        if (picker.isMouseOver(event.x(), event.y())) {
            picker.onClick(event, doubleClick);
            return;
        }

        int col = colAt(event.x()), row = rowAt(event.y());
        if (!inGrid(col, row)) return;

        painting = true;
        erasing = cells[row][col] != 0;
        lastCol = col;
        lastRow = row;
        paint(col, row);
        onChange.accept(copy(cells));
    }

    @Override
    public void onDrag(@NonNull MouseButtonEvent event, double dragX, double dragY) {
        if (!painting) {
            picker.onDrag(event, dragX, dragY);
            return;
        }

        int col = colAt(event.x()), row = rowAt(event.y());


        int steps = Math.max(Math.abs(col - lastCol), Math.abs(row - lastRow));
        for (int i = 1; i <= steps; i++) {
            int c = lastCol + Math.round((col - lastCol) * i / (float) steps);
            int r = lastRow + Math.round((row - lastRow) * i / (float) steps);
            if (inGrid(c, r)) paint(c, r);
        }

        lastCol = col;
        lastRow = row;
        if (steps > 0) onChange.accept(copy(cells));
    }

    @Override
    public void onRelease(@NonNull MouseButtonEvent event) {
        painting = false;
        picker.onRelease(event);
    }

    private void paint(int col, int row) {
        cells[row][col] = erasing ? 0 : brush;
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}