package fpinscala.exercises.laziness

import LazyList.*

enum LazyList[+A]:
  case Empty
  case Cons(h: () => A, t: () => LazyList[A])

  def toList: List[A] = this match
    case Empty      => Nil
    case Cons(h, t) => h() :: t().toList

  def foldRight[B](
      z: => B
  )(
      f: (A, => B) => B
  ): B = // The arrow `=>` in front of the argument type `B` means that the function `f` takes its second argument by name and may choose not to evaluate it.
    this match
      case Cons(h, t) =>
        f(
          h(),
          t().foldRight(z)(f)
        ) // If `f` doesn't evaluate its second argument, the recursion never occurs.
      case _ => z

  def exists(p: A => Boolean): Boolean =
    foldRight(false)((a, b) =>
      p(a) || b
    ) // Here `b` is the unevaluated recursive step that folds the tail of the lazy list. If `p(a)` returns `true`, `b` will never be evaluated and the computation terminates early.

  @annotation.tailrec
  final def find(f: A => Boolean): Option[A] = this match
    case Empty      => None
    case Cons(h, t) => if (f(h())) Some(h()) else t().find(f)

  def take(n: Int): LazyList[A] = this match
    case Cons(h, t) if n > 1  => cons(h(), t().take(n - 1))
    case Cons(h, _) if n == 1 => cons(h(), empty)
    case _                    => empty

  def drop(n: Int): LazyList[A] = this match
    case Cons(h, t) if n > 0 => t().drop(n - 1)
    case _                   => this

  def takeWhile(p: A => Boolean): LazyList[A] = this match
    case Cons(h, t) =>
      lazy val hh = h()
      if p(hh) then cons(hh, t().takeWhile(p)) else empty
    case _ => empty

  def takeWhileWithFoldRight(p: A => Boolean): LazyList[A] =
    this.foldRight(empty)((x, acc) => if p(x) then cons(x, acc) else empty)

  def forAll(p: A => Boolean): Boolean = this match
    case Cons(h, t) => p(h()) && t().forAll(p)
    case _          => true

  def forAllWithFoldRight(p: A => Boolean): Boolean =
    foldRight(true)((x, acc) => p(x) && acc)

  def headOption: Option[A] = foldRight(None: Option[A])((x, _) => Some(x))

  // 5.7 map, filter, append, flatmap using foldRight. Part of the exercise is
  // writing your own function signatures.

  // def map[B](f: (=> A) => B): LazyList[B] = this match
  //   case Cons(h, t) => cons(f(h()), t().map(f))
  //   case _          => empty

  def map[B](f: (=> A) => B): LazyList[B] =
    foldRight(empty)((h, acc) => cons(f(h), acc))

  def filter(f: (=> A) => Boolean): LazyList[A] =
    foldRight(empty)((h, acc) => if f(h) then cons(h, acc) else acc)

  def append[B >: A](bs: => LazyList[B]): LazyList[B] =
    foldRight(bs)((h, acc) => cons(h, acc))

  def flatMap[B](f: (=> A) => LazyList[B]): LazyList[B] =
    foldRight(empty)((h, acc) => f(h).append(acc))

  def mapViaUnfold[B](f: (=> A) => B): LazyList[B] =
    unfold(this)(l => l.headOption.map(h => (f(h), l.drop(1))))

  // Answer:
  // def mapViaUnfold[B](f: A => B): LazyList[B] =
  //   unfold(this):
  //     case Cons(h, t) => Some((f(h()), t()))
  //     case _ => None

  def takeViaUnfold(n: Int): LazyList[A] =
    unfold((n, this)):
      case (1, Cons(h, _))          => Some((h(), (0, empty)))
      case (v, Cons(h, t)) if v > 1 => Some((h(), (v - 1, t())))
      case _                        => None

  // My first try (Passed test):
  // def takeViaUnfold(n: Int): LazyList[A] =
  //   unfold((n, () => this)): (x, l) =>
  //     if x == 0 then None
  //     else
  //       (x, l()) match
  //         case (v, Cons(h, t)) if v > 0 => Some((h(), (v - 1, t)))
  //         case _                        => None

  // Answer:
  // def takeViaUnfold(n: Int): LazyList[A] =
  //   unfold((this, n)):
  //     case (Cons(h, t), 1) => Some((h(), (empty, 0)))
  //     case (Cons(h, t), n) if n > 1 => Some((h(), (t(), n-1)))
  //     case _ => None

  def takeWhileViaUnfold(f: A => Boolean): LazyList[A] =
    unfold(() => this): l =>
      l() match
        case Cons(h, t) =>
          val hh = h()
          if f(hh) then Some((hh, t)) else None
        case _ => None

  def zipWith[B, C](s2: LazyList[B])(f: (A, B) => C): LazyList[C] =
    unfold((this, s2)):
      case (Cons(h1, t1), Cons(h2, t2)) => Some(f(h1(), h2()), (t1(), t2()))
      case _                            => None

  def zipAll[B](s2: LazyList[B]): LazyList[(Option[A], Option[B])] =
    unfold((this, s2)):
      case (Cons(h1, t1), Cons(h2, t2)) =>
        Some((Some(h1()), Some(h2())), (t1(), t2()))
      case (Cons(h, t), Empty) => Some((Some(h()), None), (t(), empty))
      case (Empty, Cons(h, t)) => Some((None, Some(h())), (empty, t()))
      case _                   => None

  // def startsWith[B](s: LazyList[B]): Boolean = s match
  //   case Empty => true
  //   case _ =>
  //     this.headOption == s.headOption && (this.drop(1).startsWith(s.drop(1)))

  // def startsWith[B](s: LazyList[B]): Boolean =
  //   this.zipWith(s)((h1, h2) => h1 == h2).takeWhile(_ == true).toList == s
  //     .map(_ => true)
  //     .toList

  def startsWith[A](prefix: LazyList[A]): Boolean =
    zipAll(prefix).takeWhile(_._2.isDefined).forAll((a1, a2) => a1 == a2)

  def tails: LazyList[LazyList[A]] =
    val nonEmptySuffixes = unfold(this):
      case x @ Cons(_, t) => Some(x, t())
      case _              => None
    nonEmptySuffixes.append(LazyList(empty[A]))

  def scanRight[B](z: => B)(f: (A, => B) => B): LazyList[B] =
    foldRight[(B, LazyList[B])]((z, cons(z, empty)))((x, state) =>
      lazy val suffixState = state
      val next = f(x, suffixState._1)
      (next, cons(next, suffixState._2))
    )._2

object LazyList:
  def cons[A](hd: => A, tl: => LazyList[A]): LazyList[A] =
    lazy val head = hd
    lazy val tail = tl
    Cons(() => head, () => tail)

  def empty[A]: LazyList[A] = Empty

  def apply[A](as: A*): LazyList[A] =
    if as.isEmpty then empty
    else cons(as.head, apply(as.tail*))

  val ones: LazyList[Int] = LazyList.cons(1, ones)

  def continually[A](a: A): LazyList[A] = LazyList.cons(a, continually(a))

  def from(n: Int): LazyList[Int] = LazyList.cons(n, from(n + 1))

  lazy val fibs: LazyList[Int] =
    def go(curr: Int, next: Int): LazyList[Int] =
      cons(curr, go(next, curr + next))
    go(0, 1)

  def unfold[A, S](state: S)(f: S => Option[(A, S)]): LazyList[A] = f(
    state
  ) match
    case Some(a, s) => cons(a, unfold(s)(f))
    case None       => empty

  lazy val fibsViaUnfold: LazyList[Int] =
    unfold((0, 1))((curr, next) => Some(curr, (next, curr + next)))

  def fromViaUnfold(n: Int): LazyList[Int] = unfold(n)(s => Some(s, s + 1))

  def continuallyViaUnfold[A](a: A): LazyList[A] = unfold(a)(_ => Some(a, a))

  lazy val onesViaUnfold: LazyList[Int] = unfold(1)(_ => Some(1, 1))
