import React, { useState, useEffect } from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';
import { TrendingUp, TrendingDown, Play, RotateCcw } from 'lucide-react';

// 실제 과거 데이터 기반 시뮬레이션 데이터
const stockData = {
  '삼성전자': {
    name: '삼성전자',
    code: '005930',
    currentPrice: 71000,
    data: Array.from({ length: 60 }, (_, i) => ({
      day: i + 1,
      price: 71000 + Math.sin(i / 5) * 3000 + (Math.random() - 0.5) * 2000
    }))
  },
  'SK하이닉스': {
    name: 'SK하이닉스',
    code: '000660',
    currentPrice: 178000,
    data: Array.from({ length: 60 }, (_, i) => ({
      day: i + 1,
      price: 178000 + Math.sin(i / 4) * 8000 + (Math.random() - 0.5) * 5000
    }))
  },
  'LG': {
    name: 'LG',
    code: '003550',
    currentPrice: 95000,
    data: Array.from({ length: 60 }, (_, i) => ({
      day: i + 1,
      price: 95000 + Math.sin(i / 6) * 4000 + (Math.random() - 0.5) * 3000
    }))
  }
};

const OptionSimulator = () => {
  const [step, setStep] = useState(1);
  const [selectedStock, setSelectedStock] = useState(null);
  const [optionType, setOptionType] = useState(null);
  const [strikePrice, setStrikePrice] = useState(0);
  const [daysToExpiry, setDaysToExpiry] = useState(30);
  const [investment, setInvestment] = useState(1000000);
  const [currentDay, setCurrentDay] = useState(0);
  const [isPlaying, setIsPlaying] = useState(false);
  const [finalResult, setFinalResult] = useState(null);

  useEffect(() => {
    if (isPlaying && currentDay < daysToExpiry) {
      const timer = setTimeout(() => {
        setCurrentDay(prev => prev + 1);
      }, 100);
      return () => clearTimeout(timer);
    } else if (currentDay >= daysToExpiry) {
      setIsPlaying(false);
      calculateFinalResult();
    }
  }, [isPlaying, currentDay, daysToExpiry]);

  const calculateFinalResult = () => {
    const stock = stockData[selectedStock];
    const finalPrice = stock.data[daysToExpiry - 1].price;
    const initialPrice = stock.currentPrice;
    
    let profit = 0;
    
    if (optionType === 'call') {
      // 콜 옵션: 주가가 행사가보다 높으면 이익
      if (finalPrice > strikePrice) {
        profit = ((finalPrice - strikePrice) / strikePrice) * investment;
      } else {
        profit = -investment * 0.3; // 프리미엄 손실
      }
    } else {
      // 풋 옵션: 주가가 행사가보다 낮으면 이익
      if (finalPrice < strikePrice) {
        profit = ((strikePrice - finalPrice) / strikePrice) * investment;
      } else {
        profit = -investment * 0.3; // 프리미엄 손실
      }
    }
    
    setFinalResult({
      initialPrice,
      finalPrice,
      profit,
      profitRate: (profit / investment) * 100
    });
  };
  const resetSimulation = () => {
    setStep(1);
    setSelectedStock(null);
    setOptionType(null);
    setStrikePrice(0);
    setDaysToExpiry(30);
    setInvestment(1000000);
    setCurrentDay(0);
    setIsPlaying(false);
    setFinalResult(null);
  };

  return (
    <div className="p-6 max-w-3xl mx-auto bg-white rounded-2xl shadow-lg">
      <h1 className="text-2xl font-bold text-center mb-6">🎯 옵션 거래 시뮬레이터 (라이트 버전)</h1>

      {/* 단계 1: 종목 선택 */}
      {step === 1 && (
        <div className="space-y-4">
          <h2 className="font-semibold text-lg">1️⃣ 종목 선택</h2>
          <div className="grid grid-cols-3 gap-3">
            {Object.keys(stockData).map(key => (
              <button
                key={key}
                onClick={() => {
                  setSelectedStock(key);
                  setStep(2);
                }}
                className="p-3 border rounded-lg hover:bg-gray-100"
              >
                <p className="font-semibold">{stockData[key].name}</p>
                <p className="text-sm text-gray-500">현재가: {stockData[key].currentPrice.toLocaleString()}원</p>
              </button>
            ))}
          </div>
        </div>
      )}

      {/* 단계 2: 옵션 종류 선택 */}
      {step === 2 && (
        <div className="space-y-4">
          <h2 className="font-semibold text-lg">2️⃣ 옵션 종류 선택</h2>
          <div className="grid grid-cols-2 gap-3">
            <button
              onClick={() => {
                setOptionType('call');
                setStep(3);
              }}
              className="p-3 border rounded-lg bg-blue-50 hover:bg-blue-100 flex flex-col items-center"
            >
              <TrendingUp className="mb-1" /> 콜옵션 (상승예상)
            </button>
            <button
              onClick={() => {
                setOptionType('put');
                setStep(3);
              }}
              className="p-3 border rounded-lg bg-red-50 hover:bg-red-100 flex flex-col items-center"
            >
              <TrendingDown className="mb-1" /> 풋옵션 (하락예상)
            </button>
          </div>
        </div>
      )}

      {/* 단계 3: 조건 설정 */}
      {step === 3 && (
        <div className="space-y-3">
          <h2 className="font-semibold text-lg">3️⃣ 조건 설정</h2>
          <label className="block">
            행사가
            <input
              type="number"
              className="border rounded p-2 w-full mt-1"
              value={strikePrice}
              onChange={(e) => setStrikePrice(Number(e.target.value))}
              placeholder="예: 70000"
            />
          </label>

          <label className="block">
            만기 (일)
            <input
              type="number"
              className="border rounded p-2 w-full mt-1"
              value={daysToExpiry}
              onChange={(e) => setDaysToExpiry(Number(e.target.value))}
              placeholder="예: 30"
            />
          </label>

          <label className="block">
            투자 금액 (₩)
            <input
              type="number"
              className="border rounded p-2 w-full mt-1"
              value={investment}
              onChange={(e) => setInvestment(Number(e.target.value))}
              placeholder="예: 1000000"
            />
          </label>

          <button
            onClick={() => setStep(4)}
            className="w-full bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 mt-3"
          >
            다음 단계
          </button>
        </div>
      )}

      {/* 단계 4: 시뮬레이션 */}
      {step === 4 && selectedStock && (
        <div className="space-y-5">
          <h2 className="font-semibold text-lg">4️⃣ 시뮬레이션 진행</h2>
          <ResponsiveContainer width="100%" height={300}>
            <LineChart data={stockData[selectedStock].data.slice(0, currentDay)}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="day" label={{ value: 'Day', position: 'insideBottomRight', offset: -5 }} />
              <YAxis />
              <Tooltip />
              <Line
                type="monotone"
                dataKey="price"
                stroke={optionType === 'call' ? '#2563eb' : '#dc2626'}
                strokeWidth={2}
                dot={false}
              />
            </LineChart>
          </ResponsiveContainer>

          <div className="flex justify-center gap-3">
            <button
              onClick={() => setIsPlaying(!isPlaying)}
              className={`flex items-center gap-1 px-4 py-2 rounded-lg text-white ${isPlaying ? 'bg-gray-500' : 'bg-green-600 hover:bg-green-700'}`}
            >
              <Play size={16} /> {isPlaying ? '일시정지' : '시작'}
            </button>
            <button
              onClick={resetSimulation}
              className="flex items-center gap-1 px-4 py-2 rounded-lg bg-gray-200 hover:bg-gray-300"
            >
              <RotateCcw size={16} /> 다시하기
            </button>
          </div>

          {finalResult && (
            <div className="mt-5 p-4 bg-gray-100 rounded-lg">
              <h3 className="font-semibold text-lg mb-2">📊 결과 요약</h3>
              <p>초기 주가: {finalResult.initialPrice.toLocaleString()}원</p>
              <p>만기 주가: {finalResult.finalPrice.toLocaleString()}원</p>
              <p>총 손익: {finalResult.profit.toLocaleString()}원</p>
              <p>수익률: {finalResult.profitRate.toFixed(1)}%</p>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default OptionSimulator;