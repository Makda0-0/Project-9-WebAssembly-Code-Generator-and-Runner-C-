
package wasmc.semantic;

import wasmc.ast.Ast;

public class MemoryLayoutTest {

    public static void main(String[] args) {

        MemoryLayout memory = new MemoryLayout();

        System.out.println("=== GLOBAL MEMORY TEST ===");

        MemoryLayout.MemorySlot globalInt =
                memory.allocateGlobal("counter", Ast.Type.INT, null);

        MemoryLayout.MemorySlot globalDouble =
                memory.allocateGlobal("price", Ast.Type.DOUBLE, null);

        MemoryLayout.MemorySlot globalArray =
                memory.allocateGlobal("numbers", Ast.Type.INT, 5);

        System.out.println("Global integer address: " +
                globalInt.getAddress());

        System.out.println("Global integer size: " +
                globalInt.getSize());

        System.out.println("Global double address: " +
                globalDouble.getAddress());

        System.out.println("Global double size: " +
                globalDouble.getSize());

        System.out.println("Global array address: " +
                globalArray.getAddress());

        System.out.println("Global array size: " +
                globalArray.getSize());

        System.out.println("\n=== STRING TEST ===");

        int firstString = memory.allocateString("Hello");
        int secondString = memory.allocateString("World");
        int repeatedString = memory.allocateString("Hello");

        System.out.println("Hello address: " + firstString);
        System.out.println("World address: " + secondString);
        System.out.println("Repeated Hello address: " + repeatedString);

        System.out.println("\n=== LOCAL ARRAY TEST ===");

        memory.beginFunction("main");

        MemoryLayout.MemorySlot localArray =
                memory.allocateLocalArray(
                        "values",
                        Ast.Type.INT,
                        10
                );

        MemoryLayout.MemorySlot localDoubleArray =
                memory.allocateLocalArray(
                        "measurements",
                        Ast.Type.DOUBLE,
                        3
                );

        MemoryLayout.FunctionLayout layout =
                memory.finishFunction();

        System.out.println("Local array offset: " +
                localArray.getAddress());

        System.out.println("Local array size: " +
                localArray.getSize());

        System.out.println("Local double array offset: " +
                localDoubleArray.getAddress());

        System.out.println("Local double array size: " +
                localDoubleArray.getSize());

        System.out.println("Total function frame size: " +
                layout.getFrameSize());

        System.out.println("\n=== STACK TEST ===");

        System.out.println("Initial stack pointer: " +
                memory.getInitialStackPointer());

        System.out.println("Initial memory pages: " +
                memory.getInitialMemoryPages());

        System.out.println("\n=== TEST COMPLETED ===");
    }
}
