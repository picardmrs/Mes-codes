/**
 * @file Set.h
 * @author Marius Picard, Rayan Ramdani
 * @brief Modèle de classe Set : ensemble d'éléments de type T.
 */
#ifndef SET_H
#define SET_H

#include <iostream>

template <typename T> class Set;
template <typename T> Set<T> image(const Set<T> & set, T (*function)(T));

/**
 * @brief Ensemble sans doublons, rangé dans une liste chaînée.
 *
 * T doit avoir l'opérateur ==, la recopie et l'affectation.
 */
template <typename T> class Set {

public:
  /// @brief Construit l'ensemble vide.
  Set();

  /// @brief Construit le singleton {x}.
  Set(const T & x);

  /// @brief Vide l'ensemble.
  void clear();

  ~Set();

  /// @return true si l'ensemble est vide
  bool isEmpty() const;

  /// @brief Écrit l'ensemble dans out sous la forme {a,b,c}.
  std::ostream & flush(std::ostream & out) const;

  /// @return true si x est dans l'ensemble
  bool contains(const T & x) const;

  /// @return true si l'ensemble est inclus dans other
  bool isSubsetOf(const Set & other) const;

  /// @brief Ajoute x, seulement s'il n'y est pas déjà.
  void insert(const T & x);

  /// @brief Enlève x de l'ensemble.
  void remove(const T & x);


  /// @brief Ajoute tous nos éléments dans other.
  void insertInto(Set & other) const;

  /// @brief Enlève tous nos éléments de other.
  void removeFrom(Set & other) const;

  Set & operator=(const Set & other);

  Set(const Set & other);

  friend Set<T> image<>(const Set<T> & set, T (*function)(T));

private:
  /// @brief Maillon de la liste chaînée.
  class Node {
  public:
    Node(const T & value, Node * next = nullptr) : value(value), next(next) {}
    ~Node() { delete next; }
    const T & getValue() const { return value; }
    Node * getNext() const { return next; }
    void setNext(Node * next) { this->next = next; }

  private:
    T value;
    Node * next;
  };


  Node * list;

  /**
   * @brief Enlève x de la liste, en récursif.
   * @return la liste sans x
   */
  static Node * remove(Node * list, const T & x);
};

template <typename T> Set<T>::Set() : list(nullptr) {}

template <typename T> Set<T>::Set(const T & x) : list(new Node(x)) {}

template <typename T> void Set<T>::clear()
{
  delete list;
  list = nullptr;
}


template <typename T> Set<T>::~Set()
{
  clear();
}

template <typename T> bool Set<T>::isEmpty() const
{
  return list == nullptr;
}

template <typename T> std::ostream & Set<T>::flush(std::ostream & out) const
{
  out << "{";
  for (Node * p = list; p != nullptr; p = p->getNext()) {
    out << p->getValue();
    if (p->getNext() != nullptr)
      out << ",";
  }
  out << "}";
  return out;
}

template <typename T> bool Set<T>::contains(const T & x) const
{
  for (Node * p = list; p != nullptr; p = p->getNext())
    if (p->getValue() == x)
      return true;
  return false;
}

template <typename T> bool Set<T>::isSubsetOf(const Set & other) const
{
  for (Node * p = list; p != nullptr; p = p->getNext())
    if (!other.contains(p->getValue()))
      return false;
  return true;
}



template <typename T> void Set<T>::insert(const T & x)
{
  if (!contains(x))
    list = new Node(x, list);
}

template <typename T> typename Set<T>::Node * Set<T>::remove(Node * list, const T & x)
{
  if (list == nullptr)
    return nullptr;
  if (list->getValue() == x) {
    Node * next = list->getNext();
    list->setNext(nullptr);
    delete list;
    return next;
  }
  list->setNext(remove(list->getNext(), x));
  return list;
}

template <typename T> void Set<T>::remove(const T & x)
{
  list = remove(list, x);
}


template <typename T> void Set<T>::insertInto(Set & other) const
{
  for (Node * p = list; p != nullptr; p = p->getNext())
    other.insert(p->getValue());
}


template <typename T> void Set<T>::removeFrom(Set & other) const
{
  for (Node * p = list; p != nullptr; p = p->getNext())
    other.remove(p->getValue());
}

template <typename T> Set<T> & Set<T>::operator=(const Set & other)
{
  if (this != &other) {
    clear();
    other.insertInto(*this);
  }
  return *this;
}

template <typename T> Set<T>::Set(const Set & other) : list(nullptr)
{
  other.insertInto(*this);
}

/**
 * @brief Image d'un ensemble par une fonction.
 * @param set l'ensemble de départ
 * @param function la fonction à appliquer
 * @return l'ensemble des function(x) pour x dans set
 */
template <typename T> Set<T> image(const Set<T> & set, T (*function)(T))
{
  Set<T> result;
  for (typename Set<T>::Node * p = set.list; p != nullptr; p = p->getNext())
    result.insert(function(p->getValue()));
  return result;
}

/// @brief Affiche s avec cout << s.
template <typename T> std::ostream & operator<<(std::ostream & out, const Set<T> & s)
{
  return s.flush(out);
}

/// @return le singleton {x}
template <typename T> Set<T> singleton(const T & x)
{
  return Set<T>(x);
}

/// @return l'ensemble vide
template <typename T> Set<T> emptySet()
{
  return Set<T>();
}

/// @return true si a et b ont les mêmes éléments
template <typename T> bool operator==(const Set<T> & a, const Set<T> & b)
{
  return a.isSubsetOf(b) && b.isSubsetOf(a);
}

/// @return true si a est inclus dans b
template <typename T> bool operator<(const Set<T> & a, const Set<T> & b )
{
  return a.isSubsetOf(b);
}

/// @return true si a contient b
template <typename T> bool operator>(const Set<T> & a, const Set<T> & b )
{
  return b < a;
}


/// @brief Union de a et b.
template <typename T> Set<T> operator|(const Set<T> & a, const Set<T> & b )
{
  Set<T> result(a);
  b.insertInto(result);
  return result;
}

/// @brief a moins b : les éléments de a qui ne sont pas dans b.
template <typename T> Set<T> operator-(const Set<T> & a, const Set<T> & b )
{
  Set<T> result(a);
  b.removeFrom(result);
  return result;
}

/// @brief Différence symétrique : (a - b) U (b - a).
template <typename T> Set<T> operator^(const Set<T> & a, const Set<T> & b)
{
  return (a - b) | (b - a);
}

/// @brief Intersection de a et b.
template <typename T> Set<T> operator&(const Set<T> & a, const Set<T> & b)
{
  return (a | b) - (a ^ b);
}

#endif
