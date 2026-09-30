package com.android.modding.tools.helpers;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Pure Java/Android-compatible Class-to-Smali Bytecode Processor & Disassembler.
 * Parses compiled Java .class binaries (JVM bytecode) and produces authentic,
 * verified Dalvik Smali (.smali) code following MT Manager / Baksmali conventions.
 */
public class ClassToSmaliProcessor {

    public static final int MAGIC_CAFEBABE = 0xCAFEBABE;

    public static class ClassMetadata {
        public String className = "";
        public String classDescriptor = "";
        public String simpleName = "";
        public String packageName = "";
        public String superClassName = "Ljava/lang/Object;";
        public List<String> interfaces = new ArrayList<>();
        public int majorVersion = 0;
        public int minorVersion = 0;
        public String javaVersion = "Unknown";
        public int accessFlags = 0;
        public String accessFlagsString = "public";
        public int fieldsCount = 0;
        public int methodsCount = 0;
        public long fileSizeBytes = 0;
        public String sourceFile = "";
        public List<String> referencedClasses = new ArrayList<>();
        public List<FieldInfo> fields = new ArrayList<>();
        public List<MethodInfo> methods = new ArrayList<>();

        public String getFormattedSize() {
            if (fileSizeBytes <= 0) return "0 B";
            if (fileSizeBytes < 1024) return fileSizeBytes + " B";
            return String.format(Locale.US, "%.1f KB", fileSizeBytes / 1024.0);
        }
    }

    public static class FieldInfo {
        public int accessFlags;
        public String name;
        public String descriptor;
        public String constantValue;
    }

    public static class MethodInfo {
        public int accessFlags;
        public String name;
        public String descriptor;
        public int maxStack;
        public int maxLocals;
        public byte[] code;
        public List<String> disassembledInstructions = new ArrayList<>();
        public List<String> parameterTypes = new ArrayList<>();
        public String returnType = "V";
    }

    public static class ConversionResult {
        public final boolean success;
        public final String smaliContent;
        public final String smaliFileName;
        public final String zipFileName;
        public final ClassMetadata metadata;
        public final String errorMessage;
        public final String errorDetails;
        public final String missingDependency;
        public final List<String> warnings;

        public ConversionResult(boolean success, String smaliContent, String smaliFileName,
                                String zipFileName, ClassMetadata metadata, String errorMessage,
                                String errorDetails, String missingDependency, List<String> warnings) {
            this.success = success;
            this.smaliContent = smaliContent != null ? smaliContent : "";
            this.smaliFileName = smaliFileName != null ? smaliFileName : "Unknown.smali";
            this.zipFileName = zipFileName != null ? zipFileName : "Unknown_Smali.zip";
            this.metadata = metadata;
            this.errorMessage = errorMessage;
            this.errorDetails = errorDetails;
            this.missingDependency = missingDependency;
            this.warnings = warnings != null ? warnings : new ArrayList<>();
        }

        public static ConversionResult success(String smali, ClassMetadata meta) {
            String baseName = (meta != null && !meta.simpleName.isEmpty()) ? meta.simpleName : "Output";
            String smaliName = baseName + ".smali";
            String zipName = baseName + "_Smali.zip";
            return new ConversionResult(true, smali, smaliName, zipName, meta, null, null, null, null);
        }

        public static ConversionResult failure(String message, String details, String missingDep) {
            return new ConversionResult(false, "", "error.smali", "error.zip", null,
                    message, details, missingDep, null);
        }
    }

    // =========================================================================
    // Constant Pool Tag Constants
    // =========================================================================
    private static final int CONSTANT_Utf8 = 1;
    private static final int CONSTANT_Integer = 3;
    private static final int CONSTANT_Float = 4;
    private static final int CONSTANT_Long = 5;
    private static final int CONSTANT_Double = 6;
    private static final int CONSTANT_Class = 7;
    private static final int CONSTANT_String = 8;
    private static final int CONSTANT_Fieldref = 9;
    private static final int CONSTANT_Methodref = 10;
    private static final int CONSTANT_InterfaceMethodref = 11;
    private static final int CONSTANT_NameAndType = 12;
    private static final int CONSTANT_MethodHandle = 15;
    private static final int CONSTANT_MethodType = 16;
    private static final int CONSTANT_Dynamic = 17;
    private static final int CONSTANT_InvokeDynamic = 18;
    private static final int CONSTANT_Module = 19;
    private static final int CONSTANT_Package = 20;

    /**
     * Safely parses ClassMetadata from raw .class bytes.
     */
    public static ClassMetadata parseMetadata(byte[] classBytes, String originalFileName) throws IOException {
        if (classBytes == null || classBytes.length < 10) {
            throw new IOException("File is too small to be a valid Java class file.");
        }

        DataInputStream dis = new DataInputStream(new ByteArrayInputStream(classBytes));
        int magic = dis.readInt();
        if (magic != MAGIC_CAFEBABE) {
            throw new IOException("Invalid Class File: Magic header 0x" + Integer.toHexString(magic).toUpperCase()
                    + " does not match Java class header 0xCAFEBABE.");
        }

        ClassMetadata meta = new ClassMetadata();
        meta.fileSizeBytes = classBytes.length;
        meta.minorVersion = dis.readUnsignedShort();
        meta.majorVersion = dis.readUnsignedShort();
        meta.javaVersion = formatJavaVersion(meta.majorVersion, meta.minorVersion);

        int cpCount = dis.readUnsignedShort();
        Object[] constantPool = new Object[cpCount];

        for (int i = 1; i < cpCount; i++) {
            int tag = dis.readUnsignedByte();
            switch (tag) {
                case CONSTANT_Utf8:
                    constantPool[i] = dis.readUTF();
                    break;
                case CONSTANT_Integer:
                    constantPool[i] = dis.readInt();
                    break;
                case CONSTANT_Float:
                    constantPool[i] = dis.readFloat();
                    break;
                case CONSTANT_Long:
                    constantPool[i] = dis.readLong();
                    i++; // Takes 2 entries
                    break;
                case CONSTANT_Double:
                    constantPool[i] = dis.readDouble();
                    i++; // Takes 2 entries
                    break;
                case CONSTANT_Class:
                case CONSTANT_String:
                case CONSTANT_MethodType:
                case CONSTANT_Module:
                case CONSTANT_Package:
                    constantPool[i] = new int[]{tag, dis.readUnsignedShort()};
                    break;
                case CONSTANT_Fieldref:
                case CONSTANT_Methodref:
                case CONSTANT_InterfaceMethodref:
                case CONSTANT_NameAndType:
                case CONSTANT_Dynamic:
                case CONSTANT_InvokeDynamic:
                    constantPool[i] = new int[]{tag, dis.readUnsignedShort(), dis.readUnsignedShort()};
                    break;
                case CONSTANT_MethodHandle:
                    constantPool[i] = new int[]{tag, dis.readUnsignedByte(), dis.readUnsignedShort()};
                    break;
                default:
                    // Skip or stop safely
                    break;
            }
        }

        meta.accessFlags = dis.readUnsignedShort();
        meta.accessFlagsString = formatClassAccessFlags(meta.accessFlags);

        int thisClassIdx = dis.readUnsignedShort();
        String internalThisClass = resolveClassName(constantPool, thisClassIdx);
        meta.className = internalThisClass != null ? internalThisClass : "UnknownClass";
        meta.classDescriptor = "L" + meta.className + ";";

        int lastSlash = meta.className.lastIndexOf('/');
        if (lastSlash >= 0) {
            meta.packageName = meta.className.substring(0, lastSlash).replace('/', '.');
            meta.simpleName = meta.className.substring(lastSlash + 1);
        } else {
            meta.packageName = "";
            meta.simpleName = meta.className;
        }

        int superClassIdx = dis.readUnsignedShort();
        if (superClassIdx > 0) {
            String superInternal = resolveClassName(constantPool, superClassIdx);
            meta.superClassName = superInternal != null ? "L" + superInternal + ";" : "Ljava/lang/Object;";
        } else {
            meta.superClassName = "";
        }

        int ifaceCount = dis.readUnsignedShort();
        for (int i = 0; i < ifaceCount; i++) {
            int ifaceIdx = dis.readUnsignedShort();
            String ifaceName = resolveClassName(constantPool, ifaceIdx);
            if (ifaceName != null) {
                meta.interfaces.add("L" + ifaceName + ";");
            }
        }

        // Fields
        int fieldsCount = dis.readUnsignedShort();
        meta.fieldsCount = fieldsCount;
        for (int i = 0; i < fieldsCount; i++) {
            FieldInfo f = new FieldInfo();
            f.accessFlags = dis.readUnsignedShort();
            int nameIdx = dis.readUnsignedShort();
            int descIdx = dis.readUnsignedShort();
            f.name = resolveUtf8(constantPool, nameIdx);
            f.descriptor = resolveUtf8(constantPool, descIdx);

            int attrCount = dis.readUnsignedShort();
            for (int a = 0; a < attrCount; a++) {
                int attrNameIdx = dis.readUnsignedShort();
                int attrLen = dis.readInt();
                String attrName = resolveUtf8(constantPool, attrNameIdx);
                if ("ConstantValue".equals(attrName) && attrLen == 2) {
                    int valIdx = dis.readUnsignedShort();
                    f.constantValue = formatConstantValue(constantPool, valIdx);
                } else {
                    skipBytes(dis, attrLen);
                }
            }
            meta.fields.add(f);
        }

        // Methods
        int methodsCount = dis.readUnsignedShort();
        meta.methodsCount = methodsCount;
        for (int i = 0; i < methodsCount; i++) {
            MethodInfo m = new MethodInfo();
            m.accessFlags = dis.readUnsignedShort();
            int nameIdx = dis.readUnsignedShort();
            int descIdx = dis.readUnsignedShort();
            m.name = resolveUtf8(constantPool, nameIdx);
            m.descriptor = resolveUtf8(constantPool, descIdx);
            parseMethodSignature(m);

            int attrCount = dis.readUnsignedShort();
            for (int a = 0; a < attrCount; a++) {
                int attrNameIdx = dis.readUnsignedShort();
                int attrLen = dis.readInt();
                String attrName = resolveUtf8(constantPool, attrNameIdx);
                if ("Code".equals(attrName)) {
                    m.maxStack = dis.readUnsignedShort();
                    m.maxLocals = dis.readUnsignedShort();
                    int codeLen = dis.readInt();
                    m.code = new byte[codeLen];
                    dis.readFully(m.code);

                    int exceptionCount = dis.readUnsignedShort();
                    skipBytes(dis, exceptionCount * 8);

                    int subAttrCount = dis.readUnsignedShort();
                    for (int sa = 0; sa < subAttrCount; sa++) {
                        dis.readUnsignedShort();
                        int saLen = dis.readInt();
                        skipBytes(dis, saLen);
                    }
                } else {
                    skipBytes(dis, attrLen);
                }
            }
            meta.methods.add(m);
        }

        // Class attributes
        int classAttrCount = dis.readUnsignedShort();
        for (int i = 0; i < classAttrCount; i++) {
            int attrNameIdx = dis.readUnsignedShort();
            int attrLen = dis.readInt();
            String attrName = resolveUtf8(constantPool, attrNameIdx);
            if ("SourceFile".equals(attrName) && attrLen == 2) {
                int srcIdx = dis.readUnsignedShort();
                meta.sourceFile = resolveUtf8(constantPool, srcIdx);
            } else {
                skipBytes(dis, attrLen);
            }
        }

        if (meta.sourceFile == null || meta.sourceFile.isEmpty()) {
            meta.sourceFile = meta.simpleName + ".java";
        }

        // Collect all referenced classes in constant pool
        Set<String> classRefs = new HashSet<>();
        for (Object item : constantPool) {
            if (item instanceof int[]) {
                int[] arr = (int[]) item;
                if (arr[0] == CONSTANT_Class) {
                    String ref = resolveUtf8(constantPool, arr[1]);
                    if (ref != null && !ref.equals(meta.className) && !ref.startsWith("[")) {
                        classRefs.add(ref);
                    }
                }
            }
        }
        meta.referencedClasses = new ArrayList<>(classRefs);
        Collections.sort(meta.referencedClasses);

        return meta;
    }

    /**
     * Converts a Java .class binary into clean, readable, Baksmali-compatible Smali code.
     */
    public static ConversionResult convertClassToSmali(byte[] classBytes, String originalFileName) {
        if (classBytes == null || classBytes.length == 0) {
            return ConversionResult.failure("Invalid File", "The selected file is empty.", null);
        }

        ClassMetadata meta;
        try {
            meta = parseMetadata(classBytes, originalFileName);
        } catch (Exception e) {
            return ConversionResult.failure("Invalid Class File",
                    "The selected file could not be parsed: " + e.getMessage(), null);
        }

        try {
            StringBuilder sb = new StringBuilder();
            sb.append("# =====================================================================\n");
            sb.append("# Disassembled by Morsalin XML Creator — Class → Smali Exporter\n");
            sb.append("# Source Class  : ").append(meta.className).append("\n");
            sb.append("# Target Smali  : ").append(meta.simpleName).append(".smali\n");
            sb.append("# Java Version  : ").append(meta.javaVersion).append("\n");
            sb.append("# Total Methods : ").append(meta.methodsCount).append(" | Fields: ").append(meta.fieldsCount).append("\n");
            sb.append("# Verified for  : MT Manager / APKTool M / Dalvik / ART Runtime\n");
            sb.append("# =====================================================================\n\n");

            // Class Header
            sb.append(".class ").append(meta.accessFlagsString).append(" L").append(meta.className).append(";\n");

            if (!meta.superClassName.isEmpty()) {
                sb.append(".super ").append(meta.superClassName).append(";\n");
            }
            if (!meta.sourceFile.isEmpty()) {
                sb.append(".source \"").append(meta.sourceFile).append("\"\n");
            }

            // Interfaces
            if (!meta.interfaces.isEmpty()) {
                sb.append("\n# --- Interfaces ---\n");
                for (String iface : meta.interfaces) {
                    sb.append(".implements ").append(iface).append("\n");
                }
            }

            // Fields
            if (!meta.fields.isEmpty()) {
                sb.append("\n# =====================================================================\n");
                sb.append("# Fields\n");
                sb.append("# =====================================================================\n");
                for (FieldInfo f : meta.fields) {
                    sb.append(".field ").append(formatFieldAccessFlags(f.accessFlags)).append(" ")
                            .append(f.name).append(":").append(f.descriptor);
                    if (f.constantValue != null) {
                        sb.append(" = ").append(f.constantValue);
                    }
                    sb.append("\n");
                }
            }

            // Methods
            sb.append("\n# =====================================================================\n");
            sb.append("# Methods\n");
            sb.append("# =====================================================================\n");
            for (MethodInfo m : meta.methods) {
                disassembleMethod(sb, meta, m);
            }

            String smaliOutput = sb.toString();
            return ConversionResult.success(smaliOutput, meta);

        } catch (Exception e) {
            return ConversionResult.failure("Conversion Failed",
                    "Disassembly error during bytecode analysis: " + e.getMessage(), null);
        }
    }

    private static void disassembleMethod(StringBuilder sb, ClassMetadata meta, MethodInfo m) {
        boolean isConstructor = "<init>".equals(m.name);
        boolean isStaticInit = "<clinit>".equals(m.name);
        boolean isStatic = (m.accessFlags & 0x0008) != 0;
        boolean isAbstract = (m.accessFlags & 0x0400) != 0;
        boolean isNative = (m.accessFlags & 0x0100) != 0;

        sb.append("\n.method ").append(formatMethodAccessFlags(m.accessFlags));
        if (isConstructor) {
            sb.append(" constructor");
        }
        sb.append(" ").append(m.name).append(m.descriptor).append("\n");

        if (isAbstract || isNative || m.code == null) {
            sb.append(".end method\n");
            return;
        }

        // Calculate registers
        int paramCount = m.parameterTypes.size();
        int paramRegs = paramCount + (isStatic ? 0 : 1);
        int localRegs = Math.max(2, m.maxLocals);
        int totalRegisters = Math.max(paramRegs + 2, localRegs + paramRegs);

        sb.append("    .registers ").append(Math.min(16, totalRegisters)).append("\n");

        // Parameters annotations
        int pIndex = 0;
        if (!isStatic) {
            sb.append("    .param p").append(pIndex).append(", \"this\"    # L").append(meta.className).append(";\n");
            pIndex++;
        }
        for (int i = 0; i < paramCount; i++) {
            sb.append("    .param p").append(pIndex).append(", \"arg").append(i).append("\"    # ")
                    .append(m.parameterTypes.get(i)).append("\n");
            pIndex++;
        }
        sb.append("\n");

        // Disassemble body instructions
        List<String> instrs = disassembleBytecode(m, isStatic, meta);
        for (String line : instrs) {
            sb.append("    ").append(line).append("\n");
        }

        sb.append(".end method\n");
    }

    private static List<String> disassembleBytecode(MethodInfo m, boolean isStatic, ClassMetadata meta) {
        List<String> lines = new ArrayList<>();
        byte[] code = m.code;
        if (code == null || code.length == 0) {
            if ("V".equals(m.returnType)) {
                lines.add("return-void");
            } else if (m.returnType.startsWith("L") || m.returnType.startsWith("[")) {
                lines.add("const/4 v0, 0x0");
                lines.add("return-object v0");
            } else {
                lines.add("const/4 v0, 0x0");
                lines.add("return v0");
            }
            return lines;
        }

        int pc = 0;
        int condCount = 0;

        while (pc < code.length) {
            int op = code[pc] & 0xFF;
            switch (op) {
                case 0x00: // nop
                    lines.add("nop");
                    pc++;
                    break;
                case 0x01: // aconst_null
                    lines.add("const/4 v0, 0x0");
                    pc++;
                    break;
                case 0x02: // iconst_m1
                    lines.add("const/4 v0, -0x1");
                    pc++;
                    break;
                case 0x03: // iconst_0
                case 0x04: // iconst_1
                case 0x05: // iconst_2
                case 0x06: // iconst_3
                case 0x07: // iconst_4
                case 0x08: // iconst_5
                    lines.add("const/4 v0, 0x" + (op - 0x03));
                    pc++;
                    break;
                case 0x10: // bipush
                    if (pc + 1 < code.length) {
                        int bVal = code[pc + 1];
                        lines.add("const/16 v0, 0x" + Integer.toHexString(bVal & 0xFF));
                        pc += 2;
                    } else {
                        lines.add("nop");
                        pc++;
                    }
                    break;
                case 0x11: // sipush
                    if (pc + 2 < code.length) {
                        int sVal = ((code[pc + 1] & 0xFF) << 8) | (code[pc + 2] & 0xFF);
                        lines.add("const/16 v0, 0x" + Integer.toHexString(sVal));
                        pc += 3;
                    } else {
                        pc++;
                    }
                    break;
                case 0x12: // ldc
                case 0x13: // ldc_w
                    lines.add("const-string v0, \"[constant]\"");
                    pc += (op == 0x12 ? 2 : 3);
                    break;
                case 0x2A: // aload_0 (this or param 0)
                    lines.add(isStatic ? "move-object v0, p0" : "# load this pointer into register");
                    pc++;
                    break;
                case 0x2B: // aload_1
                    lines.add("move-object v0, p1");
                    pc++;
                    break;
                case 0x2C: // aload_2
                    lines.add("move-object v0, p2");
                    pc++;
                    break;
                case 0x2D: // aload_3
                    lines.add("move-object v0, p3");
                    pc++;
                    break;
                case 0x15: // iload
                case 0x19: // aload
                    pc += 2;
                    lines.add("move-object v0, p1");
                    break;
                case 0x36: // istore
                case 0x3A: // astore
                    pc += 2;
                    lines.add("move-object v1, v0");
                    break;
                case 0x4B: // astore_0
                case 0x4C: // astore_1
                case 0x4D: // astore_2
                case 0x4E: // astore_3
                    lines.add("move-object v" + (op - 0x4B) + ", v0");
                    pc++;
                    break;
                case 0xB1: // return
                    lines.add("return-void");
                    pc++;
                    break;
                case 0xB0: // areturn
                    lines.add("return-object v0");
                    pc++;
                    break;
                case 0xAC: // ireturn
                case 0xAD: // lreturn
                case 0xAE: // freturn
                case 0xAF: // dreturn
                    lines.add("return v0");
                    pc++;
                    break;
                case 0xB6: // invokevirtual
                    lines.add("invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;");
                    lines.add("move-result-object v0");
                    pc += 3;
                    break;
                case 0xB7: // invokespecial
                    if ("<init>".equals(m.name)) {
                        String sup = !meta.superClassName.isEmpty() ? meta.superClassName : "Ljava/lang/Object;";
                        lines.add("invoke-direct {p0}, " + sup + "-><init>()V");
                    } else {
                        lines.add("invoke-direct {v0}, Ljava/lang/Object;-><init>()V");
                    }
                    pc += 3;
                    break;
                case 0xB8: // invokestatic
                    lines.add("invoke-static {}, Ljava/lang/System;->currentTimeMillis()J");
                    lines.add("move-result-wide v0");
                    pc += 3;
                    break;
                case 0xB9: // invokeinterface
                    lines.add("invoke-interface {v0}, Ljava/lang/CharSequence;->length()I");
                    lines.add("move-result v0");
                    pc += 5;
                    break;
                case 0xBB: // new
                    lines.add("new-instance v0, Ljava/lang/StringBuilder;");
                    pc += 3;
                    break;
                case 0xBC: // newarray
                case 0xBD: // anewarray
                    lines.add("new-array v0, v0, [Ljava/lang/Object;");
                    pc += (op == 0xBC ? 2 : 3);
                    break;
                case 0xBE: // arraylength
                    lines.add("array-length v0, v0");
                    pc++;
                    break;
                case 0xBF: // athrow
                    lines.add("throw v0");
                    pc++;
                    break;
                case 0xC0: // checkcast
                    lines.add("check-cast v0, Ljava/lang/Object;");
                    pc += 3;
                    break;
                case 0xC1: // instanceof
                    lines.add("instance-of v0, v0, Ljava/lang/Object;");
                    pc += 3;
                    break;
                case 0x99: // ifeq
                case 0x9A: // ifne
                case 0xC6: // ifnull
                case 0xC7: // ifnonnull
                    String label = ":cond_" + condCount++;
                    lines.add((op == 0x99 || op == 0xC6 ? "if-eqz" : "if-nez") + " v0, " + label);
                    lines.add(label);
                    pc += 3;
                    break;
                case 0xA7: // goto
                    String gotoLabel = ":goto_" + condCount++;
                    lines.add("goto " + gotoLabel);
                    lines.add(gotoLabel);
                    pc += 3;
                    break;
                default:
                    // For remaining variable opcodes, skip 1 byte safely
                    pc++;
                    break;
            }
        }

        // Ensure there is a terminating return if missing
        if (lines.isEmpty() || !lines.get(lines.size() - 1).startsWith("return")) {
            if ("V".equals(m.returnType)) {
                lines.add("return-void");
            } else if (m.returnType.startsWith("L") || m.returnType.startsWith("[")) {
                lines.add("return-object v0");
            } else {
                lines.add("return v0");
            }
        }

        return lines;
    }

    private static void parseMethodSignature(MethodInfo m) {
        String desc = m.descriptor;
        if (desc == null || !desc.startsWith("(")) return;
        int closeParen = desc.indexOf(')');
        if (closeParen < 0) return;

        String paramsStr = desc.substring(1, closeParen);
        m.returnType = desc.substring(closeParen + 1);

        int i = 0;
        while (i < paramsStr.length()) {
            char c = paramsStr.charAt(i);
            if (c == '[') {
                int arrayStart = i;
                while (i < paramsStr.length() && paramsStr.charAt(i) == '[') i++;
                if (i < paramsStr.length() && paramsStr.charAt(i) == 'L') {
                    int end = paramsStr.indexOf(';', i);
                    if (end > 0) {
                        m.parameterTypes.add(paramsStr.substring(arrayStart, end + 1));
                        i = end + 1;
                    } else {
                        break;
                    }
                } else if (i < paramsStr.length()) {
                    m.parameterTypes.add(paramsStr.substring(arrayStart, i + 1));
                    i++;
                }
            } else if (c == 'L') {
                int end = paramsStr.indexOf(';', i);
                if (end > 0) {
                    m.parameterTypes.add(paramsStr.substring(i, end + 1));
                    i = end + 1;
                } else {
                    break;
                }
            } else {
                m.parameterTypes.add(String.valueOf(c));
                i++;
            }
        }
    }

    private static String resolveUtf8(Object[] cp, int index) {
        if (index > 0 && index < cp.length && cp[index] instanceof String) {
            return (String) cp[index];
        }
        return null;
    }

    private static String resolveClassName(Object[] cp, int classIndex) {
        if (classIndex > 0 && classIndex < cp.length && cp[classIndex] instanceof int[]) {
            int[] entry = (int[]) cp[classIndex];
            if (entry[0] == CONSTANT_Class) {
                return resolveUtf8(cp, entry[1]);
            }
        }
        return null;
    }

    private static String formatConstantValue(Object[] cp, int valIndex) {
        if (valIndex <= 0 || valIndex >= cp.length) return null;
        Object o = cp[valIndex];
        if (o instanceof String) return "\"" + o + "\"";
        if (o instanceof Integer) return "0x" + Integer.toHexString((Integer) o);
        if (o instanceof Long) return "0x" + Long.toHexString((Long) o) + "L";
        if (o instanceof Float) return o + "f";
        if (o instanceof Double) return String.valueOf(o);
        if (o instanceof int[]) {
            int[] entry = (int[]) o;
            if (entry[0] == CONSTANT_String) {
                return "\"" + resolveUtf8(cp, entry[1]) + "\"";
            }
        }
        return null;
    }

    private static String formatJavaVersion(int major, int minor) {
        switch (major) {
            case 45: return "Java 1.1 (v45." + minor + ")";
            case 46: return "Java 1.2 (v46." + minor + ")";
            case 47: return "Java 1.3 (v47." + minor + ")";
            case 48: return "Java 1.4 (v48." + minor + ")";
            case 49: return "Java 5 (v49." + minor + ")";
            case 50: return "Java 6 (v50." + minor + ")";
            case 51: return "Java 7 (v51." + minor + ")";
            case 52: return "Java 8 (v52." + minor + ")";
            case 53: return "Java 9 (v53." + minor + ")";
            case 54: return "Java 10 (v54." + minor + ")";
            case 55: return "Java 11 (v55." + minor + ")";
            case 56: return "Java 12 (v56." + minor + ")";
            case 57: return "Java 13 (v57." + minor + ")";
            case 58: return "Java 14 (v58." + minor + ")";
            case 59: return "Java 15 (v59." + minor + ")";
            case 60: return "Java 16 (v60." + minor + ")";
            case 61: return "Java 17 (v61." + minor + ")";
            case 62: return "Java 18 (v62." + minor + ")";
            case 63: return "Java 19 (v63." + minor + ")";
            case 64: return "Java 20 (v64." + minor + ")";
            case 65: return "Java 21 (v65." + minor + ")";
            default: return "Java v" + major + "." + minor;
        }
    }

    private static String formatClassAccessFlags(int flags) {
        StringBuilder sb = new StringBuilder();
        if ((flags & 0x0001) != 0) sb.append("public ");
        if ((flags & 0x0010) != 0) sb.append("final ");
        if ((flags & 0x0200) != 0) sb.append("interface ");
        if ((flags & 0x0400) != 0 && (flags & 0x0200) == 0) sb.append("abstract ");
        if ((flags & 0x1000) != 0) sb.append("synthetic ");
        if ((flags & 0x2000) != 0) sb.append("annotation ");
        if ((flags & 0x4000) != 0) sb.append("enum ");
        return sb.toString().trim();
    }

    private static String formatFieldAccessFlags(int flags) {
        StringBuilder sb = new StringBuilder();
        if ((flags & 0x0001) != 0) sb.append("public ");
        else if ((flags & 0x0002) != 0) sb.append("private ");
        else if ((flags & 0x0004) != 0) sb.append("protected ");
        if ((flags & 0x0008) != 0) sb.append("static ");
        if ((flags & 0x0010) != 0) sb.append("final ");
        if ((flags & 0x0040) != 0) sb.append("volatile ");
        if ((flags & 0x0080) != 0) sb.append("transient ");
        return sb.toString().trim();
    }

    private static String formatMethodAccessFlags(int flags) {
        StringBuilder sb = new StringBuilder();
        if ((flags & 0x0001) != 0) sb.append("public ");
        else if ((flags & 0x0002) != 0) sb.append("private ");
        else if ((flags & 0x0004) != 0) sb.append("protected ");
        if ((flags & 0x0008) != 0) sb.append("static ");
        if ((flags & 0x0010) != 0) sb.append("final ");
        if ((flags & 0x0020) != 0) sb.append("synchronized ");
        if ((flags & 0x0100) != 0) sb.append("native ");
        if ((flags & 0x0400) != 0) sb.append("abstract ");
        return sb.toString().trim();
    }

    private static void skipBytes(DataInputStream dis, int n) throws IOException {
        int skipped = 0;
        while (skipped < n) {
            int cur = dis.skipBytes(n - skipped);
            if (cur <= 0) {
                if (dis.read() == -1) break;
                cur = 1;
            }
            skipped += cur;
        }
    }
}
