import {
  Component,
  DestroyRef,
  ElementRef,
  afterNextRender,
  effect,
  inject,
  input,
} from '@angular/core';
import { LineChart } from 'echarts/charts';
import { GridComponent, MarkLineComponent, TooltipComponent } from 'echarts/components';
import * as echarts from 'echarts/core';
import { CanvasRenderer } from 'echarts/renderers';
import { PriceHistoryPoint } from '../../../core/models/price-history-point.model';

echarts.use([LineChart, GridComponent, TooltipComponent, MarkLineComponent, CanvasRenderer]);

@Component({
  selector: 'app-price-chart',
  template: '',
  styleUrl: './price-chart.scss',
})
export class PriceChart {
  history = input.required<PriceHistoryPoint[]>();
  targetPrice = input<number | null>(null);

  private readonly host: ElementRef<HTMLElement> = inject(ElementRef);
  private readonly destroyRef = inject(DestroyRef);
  private chart?: echarts.ECharts;

  constructor() {
    afterNextRender(() => {
      const chart = echarts.init(this.host.nativeElement);
      const resize = () => chart.resize();
      window.addEventListener('resize', resize);
      this.destroyRef.onDestroy(() => {
        window.removeEventListener('resize', resize);
        chart.dispose();
      });
      this.chart = chart;
      this.applyOption(chart);
    });

    effect(() => {
      this.history();
      this.targetPrice();
      if (this.chart) {
        this.applyOption(this.chart);
      }
    });
  }

  private applyOption(chart: echarts.ECharts): void {
    const style = getComputedStyle(document.documentElement);
    const token = (name: string) => style.getPropertyValue(name).trim();

    const points = this.history()
      .filter((point) => point.status === 'OK' && point.price !== null)
      .map((point) => [point.scrapedAt, point.price] as [string, number]);

    const target = this.targetPrice();

    chart.setOption(
      {
        textStyle: { fontFamily: token('--font-body') },
        grid: { left: 56, right: 24, top: 24, bottom: 32 },
        xAxis: {
          type: 'time',
          axisLine: { lineStyle: { color: token('--color-border') } },
          axisLabel: { color: token('--color-text-muted') },
        },
        yAxis: {
          type: 'value',
          axisLine: { show: false },
          splitLine: { lineStyle: { color: token('--color-border') } },
          axisLabel: { color: token('--color-text-muted') },
        },
        tooltip: {
          trigger: 'axis',
          valueFormatter: (value: number | string) =>
            '$' + new Intl.NumberFormat('es-CO').format(Number(value)),
        },
        series: [
          {
            type: 'line',
            data: points,
            smooth: true,
            symbolSize: 6,
            lineStyle: { color: token('--color-primary'), width: 2.5 },
            itemStyle: { color: token('--color-primary') },
            areaStyle: { color: token('--color-primary'), opacity: 0.08 },
            markLine:
              target !== null
                ? {
                    symbol: 'none',
                    silent: true,
                    lineStyle: { color: token('--color-accent'), type: 'dashed' },
                    label: { color: token('--color-accent'), formatter: 'Objetivo' },
                    data: [{ yAxis: target }],
                  }
                : undefined,
          },
        ],
      },
      true,
    );
  }
}
