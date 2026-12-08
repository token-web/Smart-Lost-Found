/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import React, { useState, useEffect } from 'react';
import { initializeApp } from 'firebase/app';
import { 
  getAuth, 
  signInWithPopup, 
  GoogleAuthProvider, 
  onAuthStateChanged, 
  signOut 
} from 'firebase/auth';
import { 
  getFirestore, 
  collection, 
  addDoc, 
  updateDoc, 
  deleteDoc, 
  doc, 
  onSnapshot, 
  query, 
  orderBy, 
  serverTimestamp 
} from 'firebase/firestore';
import firebaseConfig from '../firebase-applet-config.json';
import { 
  Package, 
  Calendar, 
  MapPin, 
  CheckCircle2, 
  Clock, 
  AlertTriangle, 
  PlusCircle, 
  ListOrdered, 
  Calculator, 
  LogOut, 
  LogIn, 
  Trash2, 
  Search, 
  Filter, 
  ShieldCheck,
  RefreshCw
} from 'lucide-react';

// Initialize Firebase
const app = initializeApp(firebaseConfig);
const db = getFirestore(app, firebaseConfig.firestoreDatabaseId);
const auth = getAuth(app);

interface LostItem {
  id: string;
  itemName: string;
  category: string;
  location: string;
  dateFound: string; // YYYY-MM-DD
  retentionDays: number;
  status: '보관중' | '반환완료' | '이관대상';
  createdAt?: any;
}

const CATEGORIES = ['전자기기', '의류/잡화', '지갑/카드', '서적/문구', '귀금속', '기타'];

export default function App() {
  const [user, setUser] = useState<any>(null);
  const [authLoading, setAuthLoading] = useState(true);
  const [activeTab, setActiveTab] = useState<'register' | 'list' | 'calculator'>('register');

  // Registration Form State (Strictly NO name, contact, student ID)
  const [itemName, setItemName] = useState('');
  const [category, setCategory] = useState(CATEGORIES[0]);
  const [location, setLocation] = useState('');
  const [dateFound, setDateFound] = useState(new Date().toISOString().split('T')[0]);
  const [retentionDays, setRetentionDays] = useState<number>(30);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [successMessage, setSuccessMessage] = useState('');

  // Items List State
  const [items, setItems] = useState<LostItem[]>([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [filterCategory, setFilterCategory] = useState('전체');
  const [filterStatus, setFilterStatus] = useState('전체');

  // Calculator Practice Tool State (습득일, 기준일, 보관 기한(일))
  const [calcDateFound, setCalcDateFound] = useState(new Date().toISOString().split('T')[0]);
  const [calcReferenceDate, setCalcReferenceDate] = useState(new Date().toISOString().split('T')[0]);
  const [calcRetentionDays, setCalcRetentionDays] = useState<number>(30);
  const [calcResult, setCalcResult] = useState<{
    elapsedDays: number;
    remainingDays: number;
    isExpired: boolean;
  } | null>(null);

  useEffect(() => {
    const unsubscribeAuth = onAuthStateChanged(auth, (currentUser) => {
      setUser(currentUser);
      setAuthLoading(false);
    });
    return () => unsubscribeAuth();
  }, []);

  useEffect(() => {
    if (!user) {
      setItems([]);
      return;
    }
    const q = query(collection(db, 'lostItems'), orderBy('dateFound', 'desc'));
    const unsubscribeSnapshot = onSnapshot(q, (snapshot) => {
      const fetchedItems: LostItem[] = [];
      snapshot.forEach((docSnap) => {
        const data = docSnap.data();
        fetchedItems.push({
          id: docSnap.id,
          itemName: data.itemName,
          category: data.category,
          location: data.location,
          dateFound: data.dateFound,
          retentionDays: data.retentionDays || 30,
          status: data.status || '보관중',
          createdAt: data.createdAt
        });
      });
      setItems(fetchedItems);
    }, (error) => {
      console.error("Firestore error:", error);
    });

    return () => unsubscribeSnapshot();
  }, [user]);

  const handleLogin = async () => {
    try {
      const provider = new GoogleAuthProvider();
      await signInWithPopup(auth, provider);
    } catch (error) {
      console.error("Login error:", error);
      alert("로그인 중 오류가 발생했습니다.");
    }
  };

  const handleLogout = async () => {
    try {
      await signOut(auth);
    } catch (error) {
      console.error("Logout error:", error);
    }
  };

  // Calculate elapsed days and status dynamically
  const calculateItemStatus = (itemDateFound: string, itemRetentionDays: number, currentStatus: string) => {
    if (currentStatus === '반환완료') return '반환완료';
    
    const found = new Date(itemDateFound);
    const today = new Date();
    // Normalize to midnight for accurate day difference
    found.setHours(0, 0, 0, 0);
    today.setHours(0, 0, 0, 0);
    
    const diffTime = today.getTime() - found.getTime();
    const elapsedDays = Math.floor(diffTime / (1000 * 60 * 60 * 24));
    
    if (elapsedDays >= itemRetentionDays) {
      return '이관대상';
    }
    return '보관중';
  };

  const getRemainingDays = (itemDateFound: string, itemRetentionDays: number) => {
    const found = new Date(itemDateFound);
    const today = new Date();
    found.setHours(0, 0, 0, 0);
    today.setHours(0, 0, 0, 0);
    
    const diffTime = today.getTime() - found.getTime();
    const elapsedDays = Math.floor(diffTime / (1000 * 60 * 60 * 24));
    return {
      elapsedDays,
      remainingDays: itemRetentionDays - elapsedDays
    };
  };

  const handleRegisterItem = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!itemName.trim() || !location.trim() || !dateFound) {
      alert('모든 필수 항목을 입력해주세요.');
      return;
    }

    setIsSubmitting(true);
    try {
      await addDoc(collection(db, 'lostItems'), {
        itemName: itemName.trim(),
        category,
        location: location.trim(),
        dateFound,
        retentionDays: Number(retentionDays),
        status: '보관중',
        createdAt: serverTimestamp()
      });

      setItemName('');
      setLocation('');
      setDateFound(new Date().toISOString().split('T')[0]);
      setRetentionDays(30);
      setSuccessMessage('분실물이 성공적으로 등록되었습니다.');
      setTimeout(() => setSuccessMessage(''), 4000);
      setActiveTab('list');
    } catch (error) {
      console.error("Error adding item:", error);
      alert('등록 중 오류가 발생했습니다. 다시 시도해주세요.');
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleToggleReturn = async (item: LostItem) => {
    try {
      const newStatus = item.status === '반환완료' ? '보관중' : '반환완료';
      const docRef = doc(db, 'lostItems', item.id);
      await updateDoc(docRef, { status: newStatus });
    } catch (error) {
      console.error("Error updating status:", error);
      alert('상태 변경 중 오류가 발생했습니다.');
    }
  };

  const handleDeleteItem = async (id: string) => {
    if (!window.confirm('정말 이 분실물 기록을 삭제하시겠습니까?')) return;
    try {
      await deleteDoc(doc(db, 'lostItems', id));
    } catch (error) {
      console.error("Error deleting item:", error);
      alert('삭제 중 오류가 발생했습니다.');
    }
  };

  // Practice Calculator logic
  const handleRunPracticeCalc = () => {
    const found = new Date(calcDateFound);
    const ref = new Date(calcReferenceDate);
    found.setHours(0, 0, 0, 0);
    ref.setHours(0, 0, 0, 0);

    const diffTime = ref.getTime() - found.getTime();
    const elapsedDays = Math.floor(diffTime / (1000 * 60 * 60 * 24));
    const isExpired = elapsedDays >= calcRetentionDays;
    const remainingDays = calcRetentionDays - elapsedDays;

    setCalcResult({
      elapsedDays,
      remainingDays: remainingDays > 0 ? remainingDays : 0,
      isExpired
    });
  };

  // Filtered items
  const filteredItems = items.filter(item => {
    const matchesSearch = item.itemName.toLowerCase().includes(searchTerm.toLowerCase()) ||
                          item.location.toLowerCase().includes(searchTerm.toLowerCase());
    const matchesCategory = filterCategory === '전체' || item.category === filterCategory;
    
    const computedStatus = calculateItemStatus(item.dateFound, item.retentionDays, item.status);
    const matchesStatus = filterStatus === '전체' || computedStatus === filterStatus;

    return matchesSearch && matchesCategory && matchesStatus;
  });

  if (authLoading) {
    return (
      <div className="min-h-screen bg-slate-50 flex items-center justify-center">
        <div className="flex flex-col items-center gap-4">
          <RefreshCw className="w-8 h-8 text-blue-600 animate-spin" />
          <p className="text-slate-600 font-medium">시스템을 불러오는 중입니다...</p>
        </div>
      </div>
    );
  }

  if (!user) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-50 via-indigo-50 to-slate-100 flex items-center justify-center p-4">
        <div className="bg-white rounded-2xl shadow-xl border border-slate-100 p-8 max-w-md w-full text-center">
          <div className="w-16 h-16 bg-blue-100 text-blue-600 rounded-2xl flex items-center justify-center mx-auto mb-6 shadow-inner">
            <Package className="w-8 h-8" />
          </div>
          <h1 className="text-2xl font-bold text-slate-900 mb-2">스마트 분실물 관리 시스템</h1>
          <p className="text-slate-500 text-sm mb-8 leading-relaxed">
            학내 분실물 등록, 보관 기한 산정 및 파이어베이스 연동 관리 솔루션입니다. 시작하려면 구글 계정으로 로그인해주세요.
          </p>
          <button
            onClick={handleLogin}
            className="w-full flex items-center justify-center gap-3 bg-blue-600 hover:bg-blue-700 text-white font-medium py-3 px-6 rounded-xl transition-all shadow-lg shadow-blue-500/25 active:scale-[0.98]"
          >
            <LogIn className="w-5 h-5" />
            <span>Google 계정으로 로그인</span>
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-100 text-slate-900 font-sans">
      {/* Top Header */}
      <header className="bg-white border-b border-slate-200 sticky top-0 z-30 shadow-xs">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 bg-blue-600 text-white rounded-xl flex items-center justify-center shadow-md shadow-blue-500/20">
              <Package className="w-5 h-5" />
            </div>
            <div>
              <h1 className="font-bold text-lg text-slate-900">분실물 관리 시스템</h1>
              <p className="text-xs text-slate-500">보관 기한 산정 및 파이어베이스 연동</p>
            </div>
          </div>

          <div className="flex items-center gap-4">
            <div className="hidden sm:flex items-center gap-2 bg-slate-100 px-3 py-1.5 rounded-lg text-xs font-medium text-slate-700">
              <ShieldCheck className="w-4 h-4 text-emerald-600" />
              <span>{user.email || user.displayName || '인증된 관리자'}</span>
            </div>
            <button
              onClick={handleLogout}
              className="flex items-center gap-1.5 text-xs font-medium text-slate-600 hover:text-red-600 bg-slate-100 hover:bg-red-50 px-3 py-2 rounded-lg transition-colors"
            >
              <LogOut className="w-4 h-4" />
              <span>로그아웃</span>
            </button>
          </div>
        </div>
      </header>

      {/* Main Container */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Navigation Tabs */}
        <div className="flex flex-wrap gap-2 mb-8 bg-white p-1.5 rounded-xl border border-slate-200 shadow-xs w-fit">
          <button
            onClick={() => setActiveTab('register')}
            className={`flex items-center gap-2 px-4 py-2.5 rounded-lg text-sm font-medium transition-all ${
              activeTab === 'register'
                ? 'bg-blue-600 text-white shadow-sm'
                : 'text-slate-600 hover:text-slate-900 hover:bg-slate-50'
            }`}
          >
            <PlusCircle className="w-4 h-4" />
            <span>분실물 등록</span>
          </button>

          <button
            onClick={() => setActiveTab('list')}
            className={`flex items-center gap-2 px-4 py-2.5 rounded-lg text-sm font-medium transition-all ${
              activeTab === 'list'
                ? 'bg-blue-600 text-white shadow-sm'
                : 'text-slate-600 hover:text-slate-900 hover:bg-slate-50'
            }`}
          >
            <ListOrdered className="w-4 h-4" />
            <span>분실물 목록 및 관리 ({items.length})</span>
          </button>

          <button
            onClick={() => setActiveTab('calculator')}
            className={`flex items-center gap-2 px-4 py-2.5 rounded-lg text-sm font-medium transition-all ${
              activeTab === 'calculator'
                ? 'bg-blue-600 text-white shadow-sm'
                : 'text-slate-600 hover:text-slate-900 hover:bg-slate-50'
            }`}
          >
            <Calculator className="w-4 h-4" />
            <span>보관 기한 계산기 (연습용)</span>
          </button>
        </div>

        {successMessage && (
          <div className="mb-6 bg-emerald-50 border border-emerald-200 text-emerald-800 px-4 py-3 rounded-xl flex items-center gap-3 animate-fade-in shadow-sm">
            <CheckCircle2 className="w-5 h-5 text-emerald-600 shrink-0" />
            <span className="text-sm font-medium">{successMessage}</span>
          </div>
        )}

        {/* TAB 1: REGISTER ITEM */}
        {activeTab === 'register' && (
          <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 sm:p-8 max-w-2xl mx-auto">
            <div className="border-b border-slate-100 pb-4 mb-6">
              <h2 className="text-xl font-bold text-slate-900">습득물 신규 등록</h2>
              <p className="text-xs text-slate-500 mt-1">
                물품 정보와 보관 기한을 입력하여 파이어베이스에 안전하게 저장합니다. (개인정보 입력 금지 준수)
              </p>
            </div>

            <form onSubmit={handleRegisterItem} className="space-y-6">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-2">물품명 *</label>
                <input
                  type="text"
                  value={itemName}
                  onChange={(e) => setItemName(e.target.value)}
                  placeholder="예: 검정색 가죽 지갑, 애플 무선 이어폰"
                  className="w-full px-4 py-3 rounded-xl border border-slate-300 focus:outline-hidden focus:ring-2 focus:ring-blue-500 focus:border-transparent text-sm"
                  required
                />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-6">
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-2">분류 *</label>
                  <select
                    value={category}
                    onChange={(e) => setCategory(e.target.value)}
                    className="w-full px-4 py-3 rounded-xl border border-slate-300 focus:outline-hidden focus:ring-2 focus:ring-blue-500 focus:border-transparent text-sm bg-white"
                  >
                    {CATEGORIES.map(cat => (
                      <option key={cat} value={cat}>{cat}</option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-2">발견 장소 *</label>
                  <input
                    type="text"
                    value={location}
                    onChange={(e) => setLocation(e.target.value)}
                    placeholder="예: 중앙도서관 2층 로비"
                    className="w-full px-4 py-3 rounded-xl border border-slate-300 focus:outline-hidden focus:ring-2 focus:ring-blue-500 focus:border-transparent text-sm"
                    required
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-6">
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-2">습득일 *</label>
                  <input
                    type="date"
                    value={dateFound}
                    onChange={(e) => setDateFound(e.target.value)}
                    className="w-full px-4 py-3 rounded-xl border border-slate-300 focus:outline-hidden focus:ring-2 focus:ring-blue-500 focus:border-transparent text-sm bg-white"
                    required
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-2">보관 기한 (일) *</label>
                  <input
                    type="number"
                    min="1"
                    max="365"
                    value={retentionDays}
                    onChange={(e) => setRetentionDays(Number(e.target.value))}
                    className="w-full px-4 py-3 rounded-xl border border-slate-300 focus:outline-hidden focus:ring-2 focus:ring-blue-500 focus:border-transparent text-sm"
                    required
                  />
                  <p className="text-xs text-slate-400 mt-1">기본값: 30일 (법정 보관 기한 등)</p>
                </div>
              </div>

              <div className="bg-amber-50 border border-amber-200 rounded-xl p-4 text-xs text-amber-800 leading-relaxed">
                <span className="font-semibold">주의 안내:</span> 이름, 연락처, 학번 등의 개인정보는 관련 규정에 따라 입력이 엄격히 금지되어 있습니다. 물품 정보만 등록해주세요.
              </div>

              <div className="pt-4 flex justify-end">
                <button
                  type="submit"
                  disabled={isSubmitting}
                  className="bg-blue-600 hover:bg-blue-700 text-white font-medium px-6 py-3 rounded-xl transition-all shadow-lg shadow-blue-500/20 disabled:opacity-50 text-sm flex items-center gap-2"
                >
                  {isSubmitting ? (
                    <>
                      <RefreshCw className="w-4 h-4 animate-spin" />
                      <span>등록 중...</span>
                    </>
                  ) : (
                    <>
                      <PlusCircle className="w-4 h-4" />
                      <span>등록하기</span>
                    </>
                  )}
                </button>
              </div>
            </form>
          </div>
        )}

        {/* TAB 2: ITEMS LIST & MANAGEMENT */}
        {activeTab === 'list' && (
          <div className="space-y-6">
            {/* Search and Filters */}
            <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-4 flex flex-col md:flex-row gap-4 items-center justify-between">
              <div className="relative w-full md:w-80">
                <Search className="absolute left-3.5 top-3.5 w-4 h-4 text-slate-400" />
                <input
                  type="text"
                  placeholder="물품명 또는 발견장소 검색"
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-slate-200 text-sm focus:outline-hidden focus:ring-2 focus:ring-blue-500"
                />
              </div>

              <div className="flex flex-wrap items-center gap-3 w-full md:w-auto">
                <div className="flex items-center gap-2">
                  <Filter className="w-4 h-4 text-slate-400" />
                  <span className="text-xs text-slate-500 font-medium">분류:</span>
                  <select
                    value={filterCategory}
                    onChange={(e) => setFilterCategory(e.target.value)}
                    className="border border-slate-200 rounded-lg px-3 py-2 text-xs bg-white focus:outline-hidden focus:ring-2 focus:ring-blue-500"
                  >
                    <option value="전체">전체 분류</option>
                    {CATEGORIES.map(cat => (
                      <option key={cat} value={cat}>{cat}</option>
                    ))}
                  </select>
                </div>

                <div className="flex items-center gap-2">
                  <span className="text-xs text-slate-500 font-medium">상태:</span>
                  <select
                    value={filterStatus}
                    onChange={(e) => setFilterStatus(e.target.value)}
                    className="border border-slate-200 rounded-lg px-3 py-2 text-xs bg-white focus:outline-hidden focus:ring-2 focus:ring-blue-500"
                  >
                    <option value="전체">전체 상태</option>
                    <option value="보관중">보관중</option>
                    <option value="이관대상">이관대상</option>
                    <option value="반환완료">반환완료</option>
                  </select>
                </div>
              </div>
            </div>

            {/* Items Cards / Table */}
            {filteredItems.length === 0 ? (
              <div className="bg-white rounded-2xl border border-slate-200 p-12 text-center shadow-sm">
                <Package className="w-12 h-12 text-slate-300 mx-auto mb-3" />
                <h3 className="text-base font-semibold text-slate-700 mb-1">등록된 분실물이 없습니다</h3>
                <p className="text-xs text-slate-400">새로운 분실물을 등록하거나 검색 조건을 변경해보세요.</p>
              </div>
            ) : (
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                {filteredItems.map(item => {
                  const computedStatus = calculateItemStatus(item.dateFound, item.retentionDays, item.status);
                  const { elapsedDays, remainingDays } = getRemainingDays(item.dateFound, item.retentionDays);

                  let statusBadgeStyle = "bg-blue-50 text-blue-700 border-blue-200";
                  if (computedStatus === '반환완료') {
                    statusBadgeStyle = "bg-emerald-50 text-emerald-700 border-emerald-200";
                  } else if (computedStatus === '이관대상') {
                    statusBadgeStyle = "bg-rose-50 text-rose-700 border-rose-200";
                  }

                  return (
                    <div key={item.id} className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 flex flex-col justify-between hover:shadow-md transition-shadow">
                      <div>
                        <div className="flex items-start justify-between gap-3 mb-3">
                          <span className="text-xs font-semibold px-2.5 py-1 rounded-md bg-slate-100 text-slate-700">
                            {item.category}
                          </span>
                          <span className={`text-xs font-medium px-2.5 py-1 rounded-full border ${statusBadgeStyle}`}>
                            {computedStatus}
                          </span>
                        </div>

                        <h3 className="font-bold text-lg text-slate-900 mb-3">{item.itemName}</h3>

                        <div className="space-y-2 text-xs text-slate-600 mb-6">
                          <div className="flex items-center gap-2">
                            <MapPin className="w-4 h-4 text-slate-400 shrink-0" />
                            <span>발견장소: {item.location}</span>
                          </div>
                          <div className="flex items-center gap-2">
                            <Calendar className="w-4 h-4 text-slate-400 shrink-0" />
                            <span>습득일: {item.dateFound}</span>
                          </div>
                          <div className="flex items-center gap-2">
                            <Clock className="w-4 h-4 text-slate-400 shrink-0" />
                            <span>보관기한: 총 {item.retentionDays}일</span>
                          </div>
                          <div className="bg-slate-50 p-2.5 rounded-xl mt-2 border border-slate-100">
                            <div className="flex justify-between font-medium">
                              <span className="text-slate-500">경과일: <strong className="text-slate-800">{elapsedDays}일</strong></span>
                              {computedStatus === '보관중' && (
                                <span className="text-blue-600">남은일수: <strong>{remainingDays > 0 ? remainingDays : 0}일</strong></span>
                              )}
                              {computedStatus === '이관대상' && (
                                <span className="text-rose-600 font-semibold">기한 경과</span>
                              )}
                              {computedStatus === '반환완료' && (
                                <span className="text-emerald-600 font-semibold">반환 완료됨</span>
                              )}
                            </div>
                          </div>
                        </div>
                      </div>

                      <div className="flex items-center justify-between pt-4 border-t border-slate-100 gap-2">
                        <button
                          onClick={() => handleToggleReturn(item)}
                          className={`flex-1 py-2 px-3 rounded-xl text-xs font-medium transition-colors flex items-center justify-center gap-1.5 ${
                            item.status === '반환완료'
                              ? 'bg-slate-100 text-slate-700 hover:bg-slate-200'
                              : 'bg-emerald-600 text-white hover:bg-emerald-700 shadow-sm shadow-emerald-500/20'
                          }`}
                        >
                          <CheckCircle2 className="w-3.5 h-3.5" />
                          <span>{item.status === '반환완료' ? '보관중으로 변경' : '반환완료'}</span>
                        </button>

                        <button
                          onClick={() => handleDeleteItem(item.id)}
                          title="삭제"
                          className="p-2 rounded-xl text-slate-400 hover:text-red-600 hover:bg-red-50 transition-colors"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        )}

        {/* TAB 3: CALCULATOR PRACTICE TOOL */}
        {activeTab === 'calculator' && (
          <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6 sm:p-8 max-w-xl mx-auto">
            <div className="border-b border-slate-100 pb-4 mb-6 flex items-center gap-3">
              <div className="w-10 h-10 bg-indigo-100 text-indigo-600 rounded-xl flex items-center justify-center">
                <Calculator className="w-5 h-5" />
              </div>
              <div>
                <h2 className="text-xl font-bold text-slate-900">보관 기한 연습용 계산기</h2>
                <p className="text-xs text-slate-500">습득일, 기준일, 보관 기한(일)을 입력하여 경과일 및 이관 여부를 판정합니다.</p>
              </div>
            </div>

            <div className="space-y-6">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-2">습득일 (첫 번째 입력칸)</label>
                <input
                  type="date"
                  value={calcDateFound}
                  onChange={(e) => setCalcDateFound(e.target.value)}
                  className="w-full px-4 py-3 rounded-xl border border-slate-300 text-sm focus:outline-hidden focus:ring-2 focus:ring-indigo-500 bg-white"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-2">기준일 (두 번째 입력칸)</label>
                <input
                  type="date"
                  value={calcReferenceDate}
                  onChange={(e) => setCalcReferenceDate(e.target.value)}
                  className="w-full px-4 py-3 rounded-xl border border-slate-300 text-sm focus:outline-hidden focus:ring-2 focus:ring-indigo-500 bg-white"
                />
                <p className="text-xs text-slate-400 mt-1">비교 기준이 되는 날짜입니다 (예: 오늘 또는 특정 감사일).</p>
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-2">보관 기한 (일) (세 번째 입력칸)</label>
                <input
                  type="number"
                  min="1"
                  max="365"
                  value={calcRetentionDays}
                  onChange={(e) => setCalcRetentionDays(Number(e.target.value))}
                  className="w-full px-4 py-3 rounded-xl border border-slate-300 text-sm focus:outline-hidden focus:ring-2 focus:ring-indigo-500"
                />
              </div>

              <button
                onClick={handleRunPracticeCalc}
                className="w-full bg-indigo-600 hover:bg-indigo-700 text-white font-medium py-3 px-6 rounded-xl transition-all shadow-md shadow-indigo-500/20 text-sm flex items-center justify-center gap-2"
              >
                <Calculator className="w-4 h-4" />
                <span>계산하기</span>
              </button>

              {calcResult !== null && (
                <div className="mt-6 bg-slate-50 border border-slate-200 rounded-2xl p-6 animate-fade-in space-y-4">
                  <h3 className="font-bold text-slate-800 text-sm border-b border-slate-200 pb-2">계산 결과</h3>
                  
                  <div className="grid grid-cols-2 gap-4 text-center">
                    <div className="bg-white p-4 rounded-xl border border-slate-200 shadow-xs">
                      <span className="text-xs text-slate-500 block mb-1">경과일 (기준일 - 습득일)</span>
                      <strong className="text-2xl font-bold text-slate-900">{calcResult.elapsedDays}일</strong>
                    </div>

                    <div className="bg-white p-4 rounded-xl border border-slate-200 shadow-xs">
                      <span className="text-xs text-slate-500 block mb-1">판정 결과</span>
                      {calcResult.isExpired ? (
                        <span className="inline-block px-3 py-1 bg-rose-100 text-rose-800 font-bold text-sm rounded-full">
                          이관대상
                        </span>
                      ) : (
                        <span className="inline-block px-3 py-1 bg-blue-100 text-blue-800 font-bold text-sm rounded-full">
                          보관중
                        </span>
                      )}
                    </div>
                  </div>

                  {!calcResult.isExpired && (
                    <div className="text-center bg-blue-50 text-blue-800 p-3 rounded-xl text-sm font-medium">
                      남은 일수: <strong>{calcResult.remainingDays}일</strong> (보관 기한 - 경과일)
                    </div>
                  )}

                  {calcResult.isExpired && (
                    <div className="text-center bg-rose-50 text-rose-800 p-3 rounded-xl text-sm font-medium">
                      보관 기한이 경과하여 <strong className="underline">이관대상</strong>으로 분류됩니다.
                    </div>
                  )}
                </div>
              )}
            </div>
          </div>
        )}
      </main>
    </div>
  );
}
