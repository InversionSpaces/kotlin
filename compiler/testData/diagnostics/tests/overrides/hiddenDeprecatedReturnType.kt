// RUN_PIPELINE_TILL: FRONTEND
// SCOPE_DUMP: Derived:foo, DerivedOld:foo, SubOfDerived:foo, DerivedImplicit:foo, DerivedCovariant:foo, DerivedGeneric:foo, Diamond:foo, TwoOpen:foo, TwoAbstract:foo, Derived3:foo

open class Base {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    open fun foo(): Int = 1
    open fun foo(): Long = 2
}

// Overrides only foo(): Long, hidden foo(): Int is inherited
open class Derived : Base() {
    override fun foo(): Long = 3
}

// Exact match is the hidden member
class DerivedOld : Base() {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    override fun foo(): Int = 3
}

// Derived inherits hidden foo(): Int, so it can be overridden here
class SubOfDerived : Derived() {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    override fun foo(): Int = 4
}

// Implicit return type: no selection, overrides both
class DerivedImplicit : Base() {
    override fun <!RETURN_TYPE_MISMATCH_ON_OVERRIDE!>foo<!>() = 5L
}

open class BaseCovariant {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    open fun foo(): Any = 1
    open fun foo(): CharSequence = ""
}

// No exact match: no selection, overrides both
class DerivedCovariant : BaseCovariant() {
    override fun foo(): String = ""
}

open class BaseGeneric<T> {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    open fun foo(): T = null!!
    open fun foo(): List<T> = null!!
}

// Overrides only foo(): List<T>
class DerivedGeneric : BaseGeneric<String>() {
    override fun foo(): List<String> = null!!
}

interface A1 {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    fun foo(): Int = 1
}
interface B1 {
    fun foo(): Int
}

// Both match exactly: overrides both
class Diamond : A1, B1 {
    override fun foo(): Int = 1
}

interface A2 {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    fun foo(): Int = 1
}
interface B2 {
    fun foo(): Long
}

// Overrides only B2.foo, A2.foo is inherited
class TwoOpen : A2, B2 {
    override fun foo(): Long = 2
}

interface A3 {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    fun foo(): Int
}
interface B3 {
    fun foo(): Long
}

// Overrides only B3.foo, abstract A3.foo is inherited
<!ABSTRACT_MEMBER_NOT_IMPLEMENTED!>class TwoAbstract<!> : A3, B3 {
    override fun foo(): Long = 3
}

open class Base3 {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    open fun foo(): Int = 1
    open <!CONFLICTING_OVERLOADS!>fun foo(): Long<!> = 2
    open <!CONFLICTING_OVERLOADS!>fun foo(): Short<!> = 3
}

// Two non-hidden candidates: rule does not apply
class Derived3 : Base3() {
    override fun foo(): <!RETURN_TYPE_MISMATCH_ON_OVERRIDE!>Long<!> = 4
}

/* GENERATED_FIR_TAGS: checkNotNullCall, classDeclaration, functionDeclaration, integerLiteral, interfaceDeclaration,
nullableType, stringLiteral, typeParameter */
