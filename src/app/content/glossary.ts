export interface GlossaryEntry {
  /** Anchor on the glossary page. */
  id: string;
  term: string;
  /** Short explanation. Text in `backticks` is shown as code. */
  text: string;
  /** Lesson ids ("level/chapter/lesson") that explain the term in depth. Checked by glossary.spec.ts. */
  lessons: string[];
}

const WHAT_IS_JAVA = 'basics/getting-started/what-is-java';
const FIRST_PROGRAM = 'basics/getting-started/first-program';
const POLYMORPHISM = 'intermediate/inheritance-and-interfaces/polymorphism';

/**
 * Key terms of the course. Keep it sorted loosely by topic – the page sorts alphabetically.
 * When a lesson about a term is added, link it in `lessons`.
 */
export const GLOSSARY: GlossaryEntry[] = [
  {
    id: 'jvm',
    term: 'JVM (Java Virtual Machine)',
    text: 'The program that loads and runs Java bytecode. It verifies the code, manages memory and compiles hot code to machine code at runtime.',
    lessons: [WHAT_IS_JAVA],
  },
  {
    id: 'jdk',
    term: 'JDK (Java Development Kit)',
    text: 'Everything needed to develop Java programs: the JVM, the standard library and tools such as `javac`, `java`, `jshell` and `jar`.',
    lessons: [WHAT_IS_JAVA],
  },
  {
    id: 'bytecode',
    term: 'Bytecode',
    text: 'The platform-independent instructions in `.class` files that `javac` produces and the JVM runs.',
    lessons: [WHAT_IS_JAVA],
  },
  {
    id: 'lts',
    term: 'LTS (long-term support)',
    text: 'A Java release that gets updates for many years. Every second year one release is LTS – currently Java 25.',
    lessons: [WHAT_IS_JAVA],
  },
  {
    id: 'compiler',
    term: 'Compiler',
    text: 'Translates source code into another form and reports errors first. For Java that is `javac`, which produces bytecode.',
    lessons: [WHAT_IS_JAVA, FIRST_PROGRAM],
  },
  {
    id: 'main-method',
    term: 'main method',
    text: 'Where a program starts. In Java 25 it can be as short as `void main() { … }`; the classic form is `public static void main(String[] args)`.',
    lessons: [FIRST_PROGRAM],
  },
  {
    id: 'compact-source-file',
    term: 'Compact source file',
    text: 'A `.java` file with methods and fields but no class declaration around them (Java 25, JEP 512). The compiler wraps it in a class.',
    lessons: [FIRST_PROGRAM],
  },
  {
    id: 'statement',
    term: 'Statement',
    text: 'One instruction, such as a method call or an assignment. Statements end with a semicolon `;`.',
    lessons: [FIRST_PROGRAM],
  },
  {
    id: 'string',
    term: 'String',
    text: 'A piece of text, written in double quotes: `"Hello"`. Strings are objects of the class `String` and cannot be changed (immutable).',
    lessons: [FIRST_PROGRAM],
  },
  {
    id: 'variable',
    term: 'Variable',
    text: 'A named storage place with a type, e.g. `int count = 0;`. With `var` the compiler infers the type of local variables.',
    lessons: [],
  },
  {
    id: 'primitive-type',
    term: 'Primitive type',
    text: 'One of the eight built-in value types: `byte`, `short`, `int`, `long`, `float`, `double`, `char`, `boolean`. Everything else is a reference type.',
    lessons: [],
  },
  {
    id: 'class',
    term: 'Class',
    text: 'A blueprint for objects: it declares fields (state) and methods (behavior). `new` creates an object of a class.',
    lessons: [POLYMORPHISM],
  },
  {
    id: 'object',
    term: 'Object',
    text: 'An instance of a class with its own field values. Variables of reference types hold a reference to an object, not the object itself.',
    lessons: [],
  },
  {
    id: 'record',
    term: 'Record',
    text: 'A compact class for immutable data: `record Point(int x, int y) {}` generates constructor, accessors, `equals`, `hashCode` and `toString`.',
    lessons: [],
  },
  {
    id: 'enum',
    term: 'Enum',
    text: 'A type with a fixed set of named constants, e.g. `enum Priority { LOW, MEDIUM, HIGH }`. Works well with `switch`.',
    lessons: [],
  },
  {
    id: 'interface',
    term: 'Interface',
    text: 'Declares what a type can do as method signatures. Classes `implements` it; `default` methods can add shared behavior.',
    lessons: [POLYMORPHISM],
  },
  {
    id: 'polymorphism',
    term: 'Polymorphism',
    text: 'One variable type, many object types: a `Shape` variable can hold a `Circle` or a `Rectangle`, and calls run the matching implementation.',
    lessons: [POLYMORPHISM],
  },
  {
    id: 'dynamic-dispatch',
    term: 'Dynamic dispatch',
    text: 'At runtime the JVM picks the method of the object’s actual class, not of the variable’s declared type.',
    lessons: [POLYMORPHISM],
  },
  {
    id: 'override',
    term: '@Override',
    text: 'Annotation on a method that overrides or implements another one. The compiler reports an error if nothing is overridden.',
    lessons: [POLYMORPHISM],
  },
  {
    id: 'inheritance',
    term: 'Inheritance',
    text: 'A class `extends` another class and takes over its fields and methods. Java allows only one superclass, but many interfaces.',
    lessons: [],
  },
  {
    id: 'exception',
    term: 'Exception',
    text: 'An object that signals an error and interrupts normal flow. It is thrown with `throw` and handled with `try` / `catch`.',
    lessons: [],
  },
  {
    id: 'generics',
    term: 'Generics',
    text: 'Type parameters such as `List<String>` that let one class or method work with many types – checked by the compiler.',
    lessons: [],
  },
  {
    id: 'collection',
    term: 'Collection',
    text: 'A container of objects from the collections framework, e.g. `List`, `Set` or `Map` and implementations like `ArrayList` and `HashMap`.',
    lessons: [],
  },
  {
    id: 'lambda',
    term: 'Lambda expression',
    text: 'A short anonymous function, e.g. `x -> x * 2`, that implements a functional interface.',
    lessons: [],
  },
  {
    id: 'stream',
    term: 'Stream',
    text: 'A pipeline that processes data declaratively: a source, intermediate operations like `filter` and `map`, and a terminal operation like `toList`.',
    lessons: [],
  },
  {
    id: 'pattern-matching',
    term: 'Pattern matching',
    text: 'Testing a value’s shape and extracting parts in one step, e.g. `if (obj instanceof String s)` or `case Circle(var r) ->` in a `switch`.',
    lessons: [],
  },
  {
    id: 'virtual-thread',
    term: 'Virtual thread',
    text: 'A lightweight thread managed by the JVM (Java 21+). Millions of them can run blocking I/O code without tying up OS threads.',
    lessons: [],
  },
];
