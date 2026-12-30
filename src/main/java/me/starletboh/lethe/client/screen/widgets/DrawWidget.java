package me.starletboh.lethe.client.screen.widgets;

import me.starletboh.lethe.client.render.RoundedRectState;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.function.Consumer;

public class DrawWidget extends ClickableWidget {
    private static final int MAX_GRID = 112, GAP = 6;

    private static int brush = 0xFFFFFFFF;

    private final int[][] cells;
    private final int rows, cols, cell;
    private final Consumer<int[][]> onChange;
    private final ColorPickerWidget picker;

    private boolean painting, erasing;
    private int lastCol, lastRow;

    public DrawWidget(Text label, int[][] source, Consumer<int[][]> onChange) {
        super(0, 0, 0, 0, label);
        this.cells = copy(source);
        this.rows = cells.length;
        this.cols = cells[0].length;
        this.cell = Math.max(2, MAX_GRID / Math.max(rows, cols));
        this.onChange = onChange;
        this.picker = new ColorPickerWidget(Text.literal("Brush"), brush, c -> brush = c);

        this.width = Math.max(picker.getWidth(), cols * cell) + picker.getWidth() + 5 * GAP;
        this.height = rows * cell + 3 * GAP;
    }

    private static int[][] copy(int[][] source) {
        return Arrays.stream(source).map(int[]::clone).toArray(int[][]::new);
    }

    private void placePicker() {
        picker.setPosition(getX() + rows * cell + 12 * GAP, getY());
    }

    private int colAt(double x) { return (int) Math.floor((x - getX()) / cell); }
    private int rowAt(double y) { return (int) Math.floor((y - getY()) / cell); }

    private boolean inGrid(int col, int row) {
        return col >= 0 && col < cols && row >= 0 && row < rows;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int x = getX() + col * cell, y = getY() + row * cell;
                RoundedRectState.draw(context, x, y, cell, cell, 0,
                        (row + col) % 2 == 0 ? 0xFF3A3A3A : 0xFF2A2A2A);
                if (cells[row][col] != 0) {
                    RoundedRectState.draw(context, x, y, cell, cell, 0, cells[row][col]);
                }
            }
        }

        placePicker();
        picker.render(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        placePicker();
        painting = false;

        if (picker.isMouseOver(click.x(), click.y())) {
            picker.onClick(click, doubled);
            return;
        }

        int col = colAt(click.x()), row = rowAt(click.y());
        if (!inGrid(col, row)) return;

        painting = true;
        erasing = cells[row][col] != 0;
        lastCol = col;
        lastRow = row;
        paint(col, row);
        onChange.accept(copy(cells));
    }

    @Override
    protected void onDrag(Click click, double dragX, double dragY) {
        if (!painting) {
            picker.mouseDragged(click, dragX, dragY);
            return;
        }

        int col = colAt(click.x()), row = rowAt(click.y());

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
    public void onRelease(Click click) {
        painting = false;
        picker.onRelease(click);
    }

    private void paint(int col, int row) {
        cells[row][col] = erasing ? 0 : brush;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}