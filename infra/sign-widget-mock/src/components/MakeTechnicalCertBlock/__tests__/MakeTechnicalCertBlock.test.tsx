import React from 'react';
import { shallow } from 'enzyme';

import MakeTechnicalCertBlock from '../MakeTechnicalCertBlock';


describe('MakeTechnicalCertBlock', () => {
  it('should render div with correct id', () => {
    const wrapper = shallow(<MakeTechnicalCertBlock />);
    expect(wrapper.find('#makeTechnicalCertBlock').exists()).toBeTruthy();
  });
});
