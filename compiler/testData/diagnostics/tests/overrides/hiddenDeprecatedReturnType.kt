// RUN_PIPELINE_TILL: FRONTEND
// SCOPE_DUMP: Derived:foo, DerivedOld:foo, SubOfDerived:foo, DerivedImplicit:foo, DerivedCovariant:foo, DerivedGeneric:foo, Diamond:foo, TwoOpen:foo, TwoAbstract:foo, Impl:foo, Impl3:foo, DerivedWithUnrelated:foo, NoOverride:foo, Mixed:foo, MixedOverride:foo, Derived3:foo

open class Base {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    open fun foo(): Int = 1
    open fun foo(): Long = 2
}

// Overrides only foo(): Long, hidden foo(): Int is inherited
open class Derived : Base() {
    override fun foo(): Long = 3
}

// Overrides only foo(): Int, foo(): Long is inherited
class DerivedOld : Base() {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    override fun foo(): Int = 3
}

// Derived inherits hidden foo(): Int, so it can be overridden here
class SubOfDerived : Derived() {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    override fun foo(): Int = 4
}

// Implicit return type: don't know what to override
class DerivedImplicit : Base() {
    <!NOTHING_TO_OVERRIDE!>override<!> fun foo() = 5L
}

open class BaseCovariant {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    open fun foo(): Any = 1
    open fun foo(): CharSequence = ""
}

// No exact match: don't know what to override
class DerivedCovariant : BaseCovariant() {
    <!NOTHING_TO_OVERRIDE!>override<!> fun foo(): String = ""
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

// Different supertypes, not an overload set: overrides both, mismatch with A2.foo
class TwoOpen : A2, B2 {
    override fun foo(): <!RETURN_TYPE_MISMATCH_ON_OVERRIDE!>Long<!> = 2
}

interface A3 {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    fun foo(): Int
}
interface B3 {
    fun foo(): Long
}

// Different supertypes, not an overload set: overrides both, mismatch with A3.foo
class TwoAbstract : A3, B3 {
    override fun foo(): <!RETURN_TYPE_MISMATCH_ON_OVERRIDE!>Long<!> = 3
}

interface A4 {
    fun foo(): Int
}
interface B4 {
    fun foo(): Long
}

// Hidden overload set in the declaring class: each foo overrides only its exact match
class Impl : A4, B4 {
    override fun foo(): Int = 1
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    override fun foo(): Long = 2
}

interface C4 {
    fun foo(): Short
}

// Hidden overload set in the declaring class, third supertype is left unimplemented
<!ABSTRACT_MEMBER_NOT_IMPLEMENTED!>class Impl3<!> : A4, B4, C4 {
    override fun foo(): Int = 1
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    override fun foo(): Long = 2
}

interface Unrelated {
    fun foo(x: Int) {}
}

// Several supertypes: overrides only foo(): Long, foo(): Int is inherited
class DerivedWithUnrelated : Base(), Unrelated {
    override fun foo(): Long = 3
}

// Several supertypes, no override: Base's overloads are not merged, both are inherited
class NoOverride : Base(), Unrelated

interface OtherLong {
    fun foo(): Long
}

// foo(): Long of Base and OtherLong is a regular intersection, hidden foo(): Int stays separate
class Mixed : Base(), OtherLong

// Overrides Base.foo(): Long and OtherLong.foo(), hidden foo(): Int is inherited
class MixedOverride : Base(), OtherLong {
    override fun foo(): Long = 5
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
