// WITH_STDLIB
// Fails on JS and Wasm (and presumably Native): klib signatures don't include return types, so CONFLICTING_KLIB_SIGNATURES_ERROR

interface IInt {
    fun foo(): Int
}

open class Base : IInt {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    override fun foo(): Int = 1
    open fun foo(): Long = 2
}

// Overrides only foo(): Long, hidden foo(): Int is inherited
open class Derived : Base() {
    override fun foo(): Long = 3
}

// Overrides only foo(): Int, foo(): Long is inherited
class DerivedOld : Base() {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    override fun foo(): Int = 10
}

// Derived inherits hidden foo(): Int, so it can be overridden here
class SubOfDerived : Derived() {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    override fun foo(): Int = 4
}

interface IGeneric<T> {
    fun foo(): T
}

open class BaseGeneric<T>(val t: T) : IGeneric<T> {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    override fun foo(): T = t
    open fun foo(): List<T> = listOf(t)
}

// Overrides only foo(): List<T>
class DerivedGeneric : BaseGeneric<String>("a") {
    override fun foo(): List<String> = listOf("b")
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

interface Unrelated {
    fun foo(x: Int) {}
}

// Several supertypes: overrides only foo(): Long, foo(): Int is inherited
class DerivedWithUnrelated : Base(), Unrelated {
    override fun foo(): Long = 3
}

// Several supertypes, no override: both Base's foos are inherited separately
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

// Inherits Base's hidden overload set without declaring anything
open class Silent : Base()

// Overrides only foo(): Long, hidden foo(): Int is inherited
class SubOfSilent : Silent() {
    override fun foo(): Long = 3
}

// Overrides only hidden foo(): Int, foo(): Long is inherited
class SubOfSilentHidden : Silent() {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    override fun foo(): Int = 10
}

open class SilentGeneric : BaseGeneric<String>("a")

// Overrides only substituted foo(): List<String>
class SubOfSilentGeneric : SilentGeneric() {
    override fun foo(): List<String> = listOf("b")
}

open class SilentMixed : Base(), OtherLong

// Overrides the intersection of Base.foo(): Long and OtherLong.foo(), hidden foo(): Int is inherited
class SubOfSilentMixed : SilentMixed() {
    override fun foo(): Long = 5
}

fun box(): String {
    if ((Derived() as IInt).foo() != 1) return "Fail Derived.foo(): Int"
    if (Derived().foo() != 3L) return "Fail Derived.foo(): Long"
    if ((Derived() as Base).foo() != 3L) return "Fail Derived.foo() via Base"

    if ((DerivedOld() as IInt).foo() != 10) return "Fail DerivedOld.foo(): Int"
    if (DerivedOld().foo() != 2L) return "Fail DerivedOld.foo(): Long"

    if ((SubOfDerived() as IInt).foo() != 4) return "Fail SubOfDerived.foo(): Int"
    if (SubOfDerived().foo() != 3L) return "Fail SubOfDerived.foo(): Long"

    if ((DerivedGeneric() as IGeneric<String>).foo() != "a") return "Fail DerivedGeneric.foo(): T"
    if (DerivedGeneric().foo() != listOf("b")) return "Fail DerivedGeneric.foo(): List<T>"

    if ((Impl() as A4).foo() != 1) return "Fail Impl.foo() via A4"
    if ((Impl() as B4).foo() != 2L) return "Fail Impl.foo() via B4"

    if ((DerivedWithUnrelated() as IInt).foo() != 1) return "Fail DerivedWithUnrelated.foo(): Int"
    if (DerivedWithUnrelated().foo() != 3L) return "Fail DerivedWithUnrelated.foo(): Long"

    if ((NoOverride() as IInt).foo() != 1) return "Fail NoOverride.foo(): Int"
    if (NoOverride().foo() != 2L) return "Fail NoOverride.foo(): Long"

    if ((Mixed() as IInt).foo() != 1) return "Fail Mixed.foo(): Int"
    if ((Mixed() as OtherLong).foo() != 2L) return "Fail Mixed.foo() via OtherLong"

    if ((MixedOverride() as IInt).foo() != 1) return "Fail MixedOverride.foo(): Int"
    if ((MixedOverride() as OtherLong).foo() != 5L) return "Fail MixedOverride.foo() via OtherLong"
    if ((MixedOverride() as Base).foo() != 5L) return "Fail MixedOverride.foo() via Base"

    if ((SubOfSilent() as IInt).foo() != 1) return "Fail SubOfSilent.foo(): Int"
    if (SubOfSilent().foo() != 3L) return "Fail SubOfSilent.foo(): Long"
    if ((SubOfSilent() as Base).foo() != 3L) return "Fail SubOfSilent.foo() via Base"

    if ((SubOfSilentHidden() as IInt).foo() != 10) return "Fail SubOfSilentHidden.foo(): Int"
    if (SubOfSilentHidden().foo() != 2L) return "Fail SubOfSilentHidden.foo(): Long"

    if ((SubOfSilentGeneric() as IGeneric<String>).foo() != "a") return "Fail SubOfSilentGeneric.foo(): T"
    if (SubOfSilentGeneric().foo() != listOf("b")) return "Fail SubOfSilentGeneric.foo(): List<T>"

    if ((SubOfSilentMixed() as IInt).foo() != 1) return "Fail SubOfSilentMixed.foo(): Int"
    if ((SubOfSilentMixed() as OtherLong).foo() != 5L) return "Fail SubOfSilentMixed.foo() via OtherLong"
    if ((SubOfSilentMixed() as Base).foo() != 5L) return "Fail SubOfSilentMixed.foo() via Base"

    return "OK"
}
