
package wasmc.semantic;

import wasmc.ast.Ast;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class MemoryLayout {

    public static final int INITIAL_GLOBAL_ADDRESS = 1024;
    public static final int INITIAL_STACK_POINTER = 65536;
    public static final int WASM_PAGE_SIZE = 65536;
    public static final int INITIAL_MEMORY_PAGES = 2;

    private int nextGlobalAddress;

    private final Map<String, MemorySlot> globalSlots;
    private final Map<String, Integer> stringAddresses;
    private final Map<String, byte[]> stringData;

    private String currentFunction;
    private int currentFrameSize;
    private Map<String, MemorySlot> currentLocalArrays;

    private final Map<String, FunctionLayout> functionLayouts;

    public MemoryLayout() {
        nextGlobalAddress = INITIAL_GLOBAL_ADDRESS;

        globalSlots = new LinkedHashMap<>();
        stringAddresses = new LinkedHashMap<>();
        stringData = new LinkedHashMap<>();
        functionLayouts = new LinkedHashMap<>();

        currentFunction = null;
        currentFrameSize = 0;
        currentLocalArrays = null;
    }

    public static int getTypeSize(Ast.Type type) {
        if (type == Ast.Type.INT) {
            return 4;
        }

        if (type == Ast.Type.DOUBLE) {
            return 8;
        }

        throw new IllegalArgumentException(
                "Void type does not occupy memory."
        );
    }

    private int alignAddress(int address, int alignment) {
        return (address + alignment - 1) / alignment * alignment;
    }

    public MemorySlot allocateGlobal(
            String name,
            Ast.Type type,
            Integer arraySize) {

        if (globalSlots.containsKey(name)) {
            throw new IllegalArgumentException(
                    "Global variable already allocated: " + name
            );
        }

        int elementSize = getTypeSize(type);

        int count = 1;

        if (arraySize != null) {
            if (arraySize <= 0) {
                throw new IllegalArgumentException(
                        "Array size must be positive."
                );
            }

            count = arraySize;
        }

        int totalSize = elementSize * count;

        nextGlobalAddress = alignAddress(
                nextGlobalAddress,
                elementSize
        );

        int address = nextGlobalAddress;

        MemorySlot slot = new MemorySlot(
                name,
                type,
                address,
                totalSize,
                arraySize != null,
                false
        );

        globalSlots.put(name, slot);
        nextGlobalAddress += totalSize;

        return slot;
    }

    public int allocateString(String value) {
        if (stringAddresses.containsKey(value)) {
            return stringAddresses.get(value);
        }

        byte[] textBytes = value.getBytes(StandardCharsets.UTF_8);
        byte[] data = new byte[textBytes.length + 1];

        System.arraycopy(
                textBytes,
                0,
                data,
                0,
                textBytes.length
        );

        data[data.length - 1] = 0;

        nextGlobalAddress = alignAddress(nextGlobalAddress, 1);

        int address = nextGlobalAddress;

        stringAddresses.put(value, address);
        stringData.put(value, data);

        nextGlobalAddress += data.length;

        return address;
    }

    public void beginFunction(String functionName) {
        if (currentFunction != null) {
            throw new IllegalStateException(
                    "Another function layout is already active."
            );
        }

        if (functionLayouts.containsKey(functionName)) {
            throw new IllegalArgumentException(
                    "Function layout already exists: " + functionName
            );
        }

        currentFunction = functionName;
        currentFrameSize = 0;
        currentLocalArrays = new LinkedHashMap<>();
    }

    public MemorySlot allocateLocalArray(
            String name,
            Ast.Type type,
            int arraySize) {

        if (currentFunction == null) {
            throw new IllegalStateException(
                    "No active function."
            );
        }

        if (arraySize <= 0) {
            throw new IllegalArgumentException(
                    "Array size must be positive."
            );
        }

        if (currentLocalArrays.containsKey(name)) {
            throw new IllegalArgumentException(
                    "Local array already allocated: " + name
            );
        }

        int elementSize = getTypeSize(type);
        int totalSize = elementSize * arraySize;

        currentFrameSize = alignAddress(
                currentFrameSize,
                elementSize
        );

        int offset = currentFrameSize;

        MemorySlot slot = new MemorySlot(
                name,
                type,
                offset,
                totalSize,
                true,
                true
        );

        currentLocalArrays.put(name, slot);
        currentFrameSize += totalSize;

        return slot;
    }

    public FunctionLayout finishFunction() {
        if (currentFunction == null) {
            throw new IllegalStateException(
                    "No active function."
            );
        }

        int finalFrameSize = alignAddress(currentFrameSize, 8);

        FunctionLayout layout = new FunctionLayout(
                currentFunction,
                finalFrameSize,
                currentLocalArrays
        );

        functionLayouts.put(currentFunction, layout);

        currentFunction = null;
        currentFrameSize = 0;
        currentLocalArrays = null;

        return layout;
    }

    public MemorySlot getGlobalSlot(String name) {
        return globalSlots.get(name);
    }

    public FunctionLayout getFunctionLayout(String name) {
        return functionLayouts.get(name);
    }

    public Integer getStringAddress(String value) {
        return stringAddresses.get(value);
    }

    public Map<String, MemorySlot> getGlobalSlots() {
        return Collections.unmodifiableMap(globalSlots);
    }

    public Map<String, Integer> getStringAddresses() {
        return Collections.unmodifiableMap(stringAddresses);
    }

    public Map<String, byte[]> getStringData() {
        Map<String, byte[]> copy = new LinkedHashMap<>();

        for (Map.Entry<String, byte[]> entry : stringData.entrySet()) {
            copy.put(entry.getKey(), entry.getValue().clone());
        }

        return Collections.unmodifiableMap(copy);
    }

    public int getNextGlobalAddress() {
        return nextGlobalAddress;
    }

    public int getInitialStackPointer() {
        return INITIAL_STACK_POINTER;
    }

    public int getInitialMemoryPages() {
        return INITIAL_MEMORY_PAGES;
    }

    public static class MemorySlot {

        private final String name;
        private final Ast.Type type;
        private final int address;
        private final int size;
        private final boolean array;
        private final boolean frameRelative;

        public MemorySlot(
                String name,
                Ast.Type type,
                int address,
                int size,
                boolean array,
                boolean frameRelative) {

            this.name = name;
            this.type = type;
            this.address = address;
            this.size = size;
            this.array = array;
            this.frameRelative = frameRelative;
        }

        public String getName() {
            return name;
        }

        public Ast.Type getType() {
            return type;
        }

        public int getAddress() {
            return address;
        }

        public int getSize() {
            return size;
        }

        public boolean isArray() {
            return array;
        }

        public boolean isFrameRelative() {
            return frameRelative;
        }
    }

    public static class FunctionLayout {

        private final String functionName;
        private final int frameSize;
        private final Map<String, MemorySlot> localArrays;

        public FunctionLayout(
                String functionName,
                int frameSize,
                Map<String, MemorySlot> localArrays) {

            this.functionName = functionName;
            this.frameSize = frameSize;

            this.localArrays = Collections.unmodifiableMap(
                    new LinkedHashMap<>(localArrays)
            );
        }

        public String getFunctionName() {
            return functionName;
        }

        public int getFrameSize() {
            return frameSize;
        }

        public Map<String, MemorySlot> getLocalArrays() {
            return localArrays;
        }

        public MemorySlot getLocalArray(String name) {
            return localArrays.get(name);
        }
    }
}
